package id.ac.rekaptf.ui.account

import id.ac.rekaptf.data.RekapRepository

/**
 * Operasi autentikasi yang dipakai ViewModel akun. Antarmuka ini memisahkan
 * logika status Google dari klien HTTP sehingga dapat diuji tanpa jaringan.
 */
internal interface AccountGateway {
    suspend fun signInWithGoogle(idToken: String): String
    suspend fun linkGoogle(idToken: String, email: String, password: String): String
    suspend fun signOut()
}

internal class RekapAccountGateway(private val repository: RekapRepository) : AccountGateway {
    override suspend fun signInWithGoogle(idToken: String): String =
        repository.signInWithGoogle(idToken)

    override suspend fun linkGoogle(idToken: String, email: String, password: String): String =
        repository.linkGoogle(idToken, email, password)

    override suspend fun signOut() = repository.signOut()
}
