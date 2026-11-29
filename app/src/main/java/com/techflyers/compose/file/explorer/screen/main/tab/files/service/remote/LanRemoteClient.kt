package com.techflyers.compose.file.explorer.screen.main.tab.files.service.remote

import android.content.Context
import com.hierynomus.msdtyp.AccessMask
import com.hierynomus.mssmb2.SMB2CreateDisposition
import com.hierynomus.mssmb2.SMB2ShareAccess
import com.hierynomus.mssmb2.SMBApiException
import com.hierynomus.smbj.SMBClient
import com.hierynomus.smbj.SmbConfig
import com.hierynomus.smbj.auth.AuthenticationContext
import com.hierynomus.smbj.session.Session
import com.hierynomus.smbj.share.DiskShare
import com.rapid7.client.dcerpc.mssrvs.ServerService
import com.rapid7.client.dcerpc.transport.SMBTransportFactories
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.UnknownHostException
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.net.SocketFactory

class LanRemoteClient(
    private val context: Context,
    private val conn: NetworkConnectionModel
) : RemoteClient {
    private var client: SMBClient? = null
    private var session: Session? = null
    private val shares = HashMap<String, DiskShare>()

    private data class EndpointParts(
        val host: String,
        val port: Int,
        val configuredRoot: String
    )

    internal companion object {
        /**
         * Strips duplicate protocol schemas, UNC backslashes, leading redundant hostnames,
         * and port prefixes (e.g. ":1445/share", "1445/share", "\\host:port\share") from path inputs.
         */
        private fun sanitizePathPrefix(rawPath: String, host: String, port: Int): String {
            var s = rawPath.trim().replace('\\', '/')
            if (s.startsWith("smb://", ignoreCase = true)) {
                s = s.substring(6)
            }
            s = s.trimStart('/')

            // Strip host if present at beginning of path (e.g. "192.168.1.100/share" or "[fe80::1]/share")
            if (host.isNotBlank()) {
                val bracketHost = "[$host]"
                if (s.startsWith(bracketHost, ignoreCase = true)) {
                    s = s.substring(bracketHost.length).trimStart('/')
                } else if (s.startsWith(host, ignoreCase = true) && s.getOrNull(host.length).let { it == null || it == '/' || it == ':' }) {
                    s = s.substring(host.length).trimStart('/')
                }
            }

            // Strip port prefix if present (e.g. ":1445/share", ":1445", "1445/share", or any ":<digits>/")
            val portStr = port.toString()
            if (s.startsWith(":$portStr/", ignoreCase = true) || s.equals(":$portStr", ignoreCase = true)) {
                s = s.substring(portStr.length + 1).trimStart('/')
            } else if (s.startsWith(":") && s.contains('/')) {
                val potentialPort = s.substring(1).substringBefore('/')
                if (potentialPort.isNotEmpty() && potentialPort.all { it.isDigit() }) {
                    s = s.substringAfter('/').trimStart('/')
                }
            } else if (s.startsWith("$portStr/", ignoreCase = true) || s.equals(portStr, ignoreCase = true)) {
                s = s.substring(portStr.length).trimStart('/')
            }

            return s.trim('/')
        }

        private fun parseEndpoint(conn: NetworkConnectionModel): EndpointParts {
            var rawHost = conn.host.trim().replace('\\', '/')
            if (rawHost.startsWith("smb://", ignoreCase = true)) {
                rawHost = rawHost.substring(6)
            }
            rawHost = rawHost.trimStart('/')

            val hostPortPart = rawHost.substringBefore('/')
            val embeddedPath = rawHost.substringAfter('/', "").trim('/')

            var parsedHost = hostPortPart
            var parsedPort = conn.port

            // Handle IPv6 bracket notation [fe80::1]:port or [fe80::1]
            if (hostPortPart.startsWith("[")) {
                val endBracket = hostPortPart.indexOf(']')
                if (endBracket > 0) {
                    parsedHost = hostPortPart.substring(1, endBracket)
                    val after = hostPortPart.substring(endBracket + 1)
                    if (after.startsWith(":")) {
                        val p = after.substring(1).toIntOrNull()
                        if (p != null && p > 0 && (parsedPort <= 0 || parsedPort == 445)) {
                            parsedPort = p
                        }
                    }
                }
            } else if (hostPortPart.contains(':')) {
                val h = hostPortPart.substringBeforeLast(':')
                val p = hostPortPart.substringAfterLast(':').toIntOrNull()
                if (h.isNotBlank() && p != null && p > 0) {
                    parsedHost = h
                    if (parsedPort <= 0 || parsedPort == 445) {
                        parsedPort = p
                    }
                }
            }

            val effectivePort = if (parsedPort > 0) parsedPort else 445
            val explicitRoot = sanitizePathPrefix(conn.rootPath, parsedHost, effectivePort)
            val cleanEmbedded = sanitizePathPrefix(embeddedPath, parsedHost, effectivePort)

            val combinedRoot = when {
                cleanEmbedded.isEmpty() && explicitRoot.isEmpty() -> ""
                cleanEmbedded.isEmpty() -> explicitRoot
                explicitRoot.isEmpty() -> cleanEmbedded
                explicitRoot.equals(cleanEmbedded, ignoreCase = true) ||
                    explicitRoot.startsWith("$cleanEmbedded/", ignoreCase = true) -> explicitRoot
                cleanEmbedded.startsWith("$explicitRoot/", ignoreCase = true) -> cleanEmbedded
                else -> "$cleanEmbedded/$explicitRoot"
            }

            return EndpointParts(
                host = parsedHost,
                port = effectivePort,
                configuredRoot = combinedRoot
            )
        }

        /**
         * Resolves a caller-supplied [path] against the connection's configured root share/folder
         * without duplicating [EndpointParts.configuredRoot] when [path] already begins with it,
         * handling ancestors, UNC syntax, protocol prefixes, and relative sub-paths safely.
         */
        fun resolveCombinedPath(conn: NetworkConnectionModel, path: String): String {
            val endpoint = parseEndpoint(conn)
            val configuredRoot = endpoint.configuredRoot
            val requestPath = sanitizePathPrefix(path, endpoint.host, endpoint.port)

            return when {
                configuredRoot.isEmpty() && requestPath.isEmpty() -> ""
                configuredRoot.isEmpty() -> requestPath
                requestPath.isEmpty() -> configuredRoot
                requestPath.equals(configuredRoot, ignoreCase = true) -> configuredRoot
                requestPath.startsWith("$configuredRoot/", ignoreCase = true) -> requestPath
                configuredRoot.startsWith("$requestPath/", ignoreCase = true) -> requestPath
                else -> "$configuredRoot/$requestPath"
            }
        }

        const val FILE_ATTRIBUTE_DIRECTORY = 0x10L

        /** Parent prefix for the paths of items listed in [path]; the root listing includes the configured share/base path. */
        fun listingParent(conn: NetworkConnectionModel, path: String): String {
            val combinedResolved = resolveCombinedPath(conn, path)
            return when {
                path == "/" || path.isBlank() -> if (combinedResolved.isNotEmpty()) "/$combinedResolved" else ""
                else -> "/" + path.trim().replace('\\', '/').trim('/')
            }
        }
    }

    private fun parseEndpoint() = parseEndpoint(conn)

    private fun resolveCombinedPath(path: String) = resolveCombinedPath(conn, path)

    private fun authContext(method: String): AuthenticationContext {
        return when {
            method == "ANONYMOUS" -> AuthenticationContext.anonymous()
            method == "GUEST" -> AuthenticationContext.guest()
            conn.username.isNotBlank() -> {
                val explicitDomain = conn.effectiveSmbDomain.trim()
                val rawUser = conn.username.trim()
                val domain = when {
                    explicitDomain.isNotEmpty() -> explicitDomain
                    rawUser.contains("\\") -> rawUser.substringBefore("\\")
                    rawUser.contains("@") -> rawUser.substringAfter("@")
                    else -> null
                }
                val user = when {
                    rawUser.contains("\\") -> rawUser.substringAfter("\\")
                    rawUser.contains("@") && explicitDomain.isEmpty() -> rawUser.substringBefore("@")
                    else -> rawUser
                }
                AuthenticationContext(user, conn.password.toCharArray(), domain)
            }
            else -> AuthenticationContext.anonymous()
        }
    }

    private fun createClient(): SMBClient {
        val connTimeoutMs = conn.effectiveConnectTimeoutSec.coerceAtLeast(3) * 1000
        val readTimeoutSec = conn.effectiveReadTimeoutSec.coerceAtLeast(5).toLong()
        val config = SmbConfig.builder()
            .withTimeout(readTimeoutSec, TimeUnit.SECONDS)
            .withSoTimeout(readTimeoutSec, TimeUnit.SECONDS)
            .withSocketFactory(ConnectTimeoutSocketFactory(connTimeoutMs))
            .build()
        return SMBClient(config)
    }

    @Synchronized
    private fun session(): Session {
        session?.takeIf { it.connection.isConnected }?.let { return it }
        disconnect()
        val endpoint = parseEndpoint()
        val connection = createClient().also { client = it }.connect(resolveHost(endpoint.host), endpoint.port)
        val primary = conn.effectiveAuthMethod.uppercase()
        // Without a username, fall back to guest, then anonymous, like the old client did
        val methods = if (conn.username.isBlank()) listOf(primary, "GUEST", "ANONYMOUS").distinct() else listOf(primary)
        var lastError: Exception? = null
        for (method in methods) {
            try {
                return connection.authenticate(authContext(method)).also { session = it }
            } catch (e: SMBApiException) {
                lastError = e
            }
        }
        disconnect()
        throw lastError ?: IOException("SMB authentication failed")
    }

    /** DNS first, then a NetBIOS broadcast for bare names like "NAS", as jcifs-ng's resolve order did. */
    private fun resolveHost(host: String): String = try {
        InetAddress.getByName(host)
        host
    } catch (e: UnknownHostException) {
        LanSmbScanner.resolveNetbiosName(host)?.hostAddress ?: throw e
    }

    private fun <T> withSession(action: (Session) -> T): T {
        val s = session()
        return try {
            action(s)
        } catch (e: Exception) {
            // A cached connection may have been dropped by the server; reconnect once.
            if (e is SMBApiException || s.connection.isConnected) throw e
            disconnect()
            action(session())
        }
    }

    @Synchronized
    private fun diskShare(s: Session, name: String): DiskShare {
        shares[name]?.takeIf { it.isConnected }?.let { return it }
        val share = s.connectShare(name) as? DiskShare
            ?: throw IOException("'$name' is not a disk share")
        shares[name] = share
        return share
    }

    /** Runs [action] with the share and the share-relative path ("a\b"; "" is the share root). */
    private fun <T> onShare(path: String, action: (DiskShare, String) -> T): T {
        val parts = resolveCombinedPath(path).split('/').filter { it.isNotEmpty() }
        if (parts.isEmpty()) throw IOException("No SMB share in path '$path'")
        return withSession { s -> action(diskShare(s, parts[0]), parts.drop(1).joinToString("\\")) }
    }


    override fun connect() {
        withSession { }
        val combined = resolveCombinedPath("")
        if (combined.isEmpty()) return
        try {
            onShare("") { share, sub ->
                if (sub.isNotEmpty() && !share.folderExists(sub)) throw FileNotFoundException(sub)
            }
        } catch (e: Exception) {
            // The session is up, so the server is reachable: the problem is the share or path.
            throw IOException(
                "Connected to SMB server, but remote path '$combined' is invalid or not accessible: ${e.message ?: e.javaClass.simpleName}",
                e
            )
        }
    }

    @Synchronized
    override fun disconnect() {
        shares.clear()
        try {
            session?.close()
        } catch (_: Throwable) {
        }
        try {
            client?.close()
        } catch (_: Throwable) {
        }
        session = null
        client = null
    }

    override fun listDirectory(path: String): List<RemoteFileItem> {
        val normalizedParent = listingParent(conn, path)

        if (resolveCombinedPath(path).isEmpty()) {
            // smbj has no share enumeration; it needs the srvsvc RPC call from smbj-rpc.
            val shareInfos = withSession { s -> ServerService(SMBTransportFactories.SRVSVC.getTransport(s)).shares1 }
            return shareInfos.mapNotNull { info ->
                val name = info.netName ?: return@mapNotNull null
                // Low 16 bits are the share type: 0 = disk. Printers, pipes and IPC are skipped.
                if (info.type and 0xFFFF != 0 || name.equals("IPC$", true) || name.equals("print$", true)) {
                    return@mapNotNull null
                }
                RemoteFileItem(name, "$normalizedParent/$name", isDirectory = true, size = 0L, modified = Date())
            }
        }

        return onShare(path) { share, sub ->
            share.list(sub).mapNotNull { entry ->
                val name = entry.fileName
                if (name.isNullOrBlank() || name == "." || name == "..") return@mapNotNull null
                val isDir = entry.fileAttributes and FILE_ATTRIBUTE_DIRECTORY != 0L
                val ts = entry.lastWriteTime?.toEpochMillis() ?: 0L
                RemoteFileItem(
                    name = name,
                    path = "$normalizedParent/$name",
                    isDirectory = isDir,
                    size = if (isDir) 0L else entry.endOfFile,
                    modified = if (ts > 0L) Date(ts) else Date()
                )
            }
        }
    }

    override fun createDirectory(path: String) {
        onShare(path) { share, sub ->
            var current = ""
            for (part in sub.split('\\').filter { it.isNotEmpty() }) {
                current = if (current.isEmpty()) part else "$current\\$part"
                if (!share.folderExists(current)) share.mkdir(current)
            }
        }
    }

    override fun delete(path: String, isDir: Boolean) {
        onShare(path) { share, sub ->
            // A path that resolves to the share root must never wipe the whole share.
            if (sub.isEmpty()) throw IOException("Refusing to delete SMB share root '$path'")
            when {
                share.fileExists(sub) -> share.rm(sub)
                share.folderExists(sub) -> share.rmdir(sub, true)
            }
        }
    }

    // delete() already removes folders recursively, as jcifs-ng did.
    override fun deleteRecursive(path: String, isDir: Boolean) = delete(path, isDir)

    override fun downloadFile(remotePath: String, localPath: String, onProgress: (Double) -> Unit) {
        onShare(remotePath) { share, sub ->
            val localFile = File(localPath)
            localFile.parentFile?.mkdirs()
            share.openFile(
                sub, setOf(AccessMask.GENERIC_READ), null, SMB2ShareAccess.ALL,
                SMB2CreateDisposition.FILE_OPEN, null
            ).use { smbFile ->
                val totalSize = try { smbFile.fileInformation.standardInformation.endOfFile } catch (_: Throwable) { -1L }
                onProgress(0.0)
                var bytesCopied = 0L
                smbFile.inputStream.use { input ->
                    localFile.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            bytesCopied += read
                            if (totalSize > 0) {
                                onProgress((bytesCopied.toDouble() / totalSize).coerceIn(0.0, 1.0))
                            }
                        }
                    }
                }
            }
            onProgress(1.0)
        }
    }

    override fun uploadFile(localPath: String, remotePath: String, onProgress: (Double) -> Unit) {
        val localFile = File(localPath)
        if (!localFile.exists()) throw FileNotFoundException("Local file not found: $localPath")
        val totalSize = localFile.length()

        val parent = RemotePaths.parent(remotePath)
        if (parent != null && parent.isNotEmpty() && parent != "/") {
            try {
                createDirectory(parent)
            } catch (_: Throwable) {
            }
        }

        onShare(remotePath) { share, sub ->
            onProgress(0.0)
            var bytesCopied = 0L
            share.openFile(
                sub, setOf(AccessMask.GENERIC_WRITE), null, SMB2ShareAccess.ALL,
                SMB2CreateDisposition.FILE_OVERWRITE_IF, null
            ).use { smbFile ->
                localFile.inputStream().use { input ->
                    smbFile.outputStream.use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            bytesCopied += read
                            if (totalSize > 0) {
                                onProgress((bytesCopied.toDouble() / totalSize).coerceIn(0.0, 1.0))
                            }
                        }
                    }
                }
            }
            onProgress(1.0)
        }
    }

    override fun createFile(path: String) {
        val parent = RemotePaths.parent(path)
        if (parent != null && parent.isNotEmpty() && parent != "/") {
            try {
                createDirectory(parent)
            } catch (_: Throwable) {
            }
        }
        onShare(path) { share, sub ->
            if (!share.fileExists(sub)) {
                share.openFile(
                    sub, setOf(AccessMask.GENERIC_WRITE), null, SMB2ShareAccess.ALL,
                    SMB2CreateDisposition.FILE_CREATE, null
                ).close()
            }
        }
    }

    override fun rename(fromPath: String, toPath: String) {
        val fromShare = resolveCombinedPath(fromPath).substringBefore('/')
        val toParts = resolveCombinedPath(toPath).split('/').filter { it.isNotEmpty() }
        if (toParts.size < 2 || !toParts[0].equals(fromShare, ignoreCase = true)) {
            throw IOException("Cannot rename '$fromPath' to '$toPath': target must be inside the same SMB share")
        }
        onShare(fromPath) { share, sub ->
            share.open(
                sub, setOf(AccessMask.DELETE), null, SMB2ShareAccess.ALL,
                SMB2CreateDisposition.FILE_OPEN, null
            ).use { it.rename(toParts.drop(1).joinToString("\\")) }
        }
    }

    override fun exists(path: String): Boolean {
        return try {
            if (resolveCombinedPath(path).isEmpty()) {
                true
            } else {
                onShare(path) { share, sub ->
                    sub.isEmpty() || share.fileExists(sub) || share.folderExists(sub)
                }
            }
        } catch (_: Throwable) {
            false
        }
    }
}

/** smbj connects its socket without a timeout, so an unreachable host would hang for minutes. */
private class ConnectTimeoutSocketFactory(private val timeoutMs: Int) : SocketFactory() {
    override fun createSocket(): Socket = Socket()

    override fun createSocket(host: String, port: Int): Socket =
        Socket().apply { connect(InetSocketAddress(host, port), timeoutMs) }

    override fun createSocket(host: String, port: Int, localHost: InetAddress?, localPort: Int): Socket =
        Socket().apply {
            bind(InetSocketAddress(localHost, localPort))
            connect(InetSocketAddress(host, port), timeoutMs)
        }

    override fun createSocket(host: InetAddress, port: Int): Socket =
        Socket().apply { connect(InetSocketAddress(host, port), timeoutMs) }

    override fun createSocket(address: InetAddress, port: Int, localAddress: InetAddress?, localPort: Int): Socket =
        Socket().apply {
            bind(InetSocketAddress(localAddress, localPort))
            connect(InetSocketAddress(address, port), timeoutMs)
        }
}
