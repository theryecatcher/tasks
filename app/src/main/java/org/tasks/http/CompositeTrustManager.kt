package org.tasks.http

import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import javax.net.ssl.X509TrustManager

/**
 * A composite trust manager that delegates to multiple trust managers.
 * This allows combining the Android system/user trust store with custom certificates.
 *
 * When checking server trust, each trust manager is tried in order. The certificate
 * is accepted if ANY of the trust managers accept it.
 */
class CompositeTrustManager(
    private val trustManagers: List<X509TrustManager>
) : X509TrustManager {

    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {
        // For client certificates, require all trust managers to accept
        trustManagers.forEach { it.checkClientTrusted(chain, authType) }
    }

    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
        // Try each trust manager until one succeeds
        val exceptions = mutableListOf<CertificateException>()

        for (trustManager in trustManagers) {
            try {
                trustManager.checkServerTrusted(chain, authType)
                return // Success! Certificate is trusted by at least one manager
            } catch (e: CertificateException) {
                exceptions.add(e)
            }
        }

        // None of the trust managers accepted the certificate
        // Throw the first exception
        throw exceptions.firstOrNull()
            ?: CertificateException("No trust managers available")
    }

    override fun getAcceptedIssuers(): Array<X509Certificate> {
        // Combine accepted issuers from all trust managers
        return trustManagers
            .flatMap { it.acceptedIssuers.toList() }
            .toTypedArray()
    }
}
