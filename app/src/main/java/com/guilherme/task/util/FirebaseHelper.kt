package com.guilherme.task.util

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.database
import com.guilherme.task.R

class FirebaseHelper {

    companion object {

        // Serviço de conexão com o banco de dados
        fun getDatabase() = Firebase.database.reference

        // Serviço de autenticação
        fun getAuth() = FirebaseAuth.getInstance()

        // Retorna o id do usuário
        fun getIdUSer() = getAuth().currentUser?.uid ?: ""

        // Verifica se o usuário está autenticado: true = autenticado / false = não autenticado
        fun isAuthenticating() = getAuth().currentUser != null

        fun validError(error: String): Int {
            return when {
                error.contains("There is no user record corresponding to this identifier") -> {
                    R.string.account_not_registered_register_fragment
                }

                error.contains("The email address is badly formatted") -> {
                    R.string.invalid_email_register_fragment
                }

                error.contains("The password is invalid or the user does not have a password") -> {
                    R.string.invalid_password_register_fragment
                }

                error.contains("The email address is already in use by another account") -> {
                    R.string.email_in_user_register_fragment
                }

                error.contains("Password should be at least 6 characters") -> {
                    R.string.strong_password_register_fragment
                }

                else -> {
                    R.string.error_generic
                }
            }
        }
    }
}
