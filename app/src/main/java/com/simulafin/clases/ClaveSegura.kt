package com.simulafin.clases

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Contraseñas protegidas con PBKDF2 y una sal aleatoria. */
object ClaveSegura {
    private const val ITERACIONES = 120000

    private fun derivar(clave: String, sal: ByteArray, rondas: Int): ByteArray {
        val spec = PBEKeySpec(clave.toCharArray(), sal, rondas, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun guardar(clave: String): String {
        val sal = ByteArray(16)
        SecureRandom().nextBytes(sal)
        val hash = derivar(clave, sal, ITERACIONES)
        val sal64 = Base64.encodeToString(sal, Base64.NO_WRAP)
        val hash64 = Base64.encodeToString(hash, Base64.NO_WRAP)
        return "pbkdf2:$ITERACIONES:$sal64:$hash64"
    }

    fun verificar(clave: String, valorGuardado: String): Boolean {
        val partes = valorGuardado.split(":")
        if (partes.size != 4 || partes[0] != "pbkdf2") return false
        return try {
            val rondas = partes[1].toInt()
            if (rondas < 10000 || rondas > 1000000) return false
            val sal = Base64.decode(partes[2], Base64.NO_WRAP)
            val hash = Base64.decode(partes[3], Base64.NO_WRAP)
            if (sal.size != 16 || hash.size != 32) return false
            MessageDigest.isEqual(hash, derivar(clave, sal, rondas))
        } catch (_: IllegalArgumentException) {
            false
        }
    }
}
