//package com.aistudyos.app.domain.usecase.auth
//
//import android.util.Patterns
//import com.aistudyos.app.core.common.models.AppException
//import com.aistudyos.app.core.common.models.Result
//import com.aistudyos.app.domain.model.User
//import com.aistudyos.app.domain.repository.AuthRepository
//import javax.inject.Inject
//
//class LoginUseCase @Inject constructor(
//    private val repo: AuthRepository
//) {
//
//    // 🔹 Email login
//    suspend operator fun invoke(email: String, password: String): Result<User> {
//
//        if (email.isBlank() || password.isBlank()) {
//            return Result.Error(Exception("Email and password are required") as AppException)
//        }
//
//        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
//            return Result.Error(Exception("Please enter a valid email") as AppException)
//        }
//
//        return repo.login(email.trim(), password)
//    }
//
//    // 🔥 Google Login (FIXED)
//    suspend fun googleLogin(token: String): Result<User> {
//
//        if (token.isBlank()) {
//            return Result.Error(Exception("Invalid Google token") as AppException)
//        }
//
//        return repo.googleLogin(token)
//    }
//}

package com.aistudyos.app.domain.usecase.auth

import android.util.Patterns
import com.aistudyos.app.core.common.models.AppException
import com.aistudyos.app.core.common.models.Result
import com.aistudyos.app.domain.model.User
import com.aistudyos.app.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repo: AuthRepository
) {

    // 🔹 Email login
    suspend operator fun invoke(email: String, password: String): Result<User> {

        if (email.isBlank() || password.isBlank()) {
            return Result.Error(
                AppException.UnknownException("Email and password are required")   // ✅ FIX
            )
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Result.Error(
                AppException.UnknownException("Please enter a valid email")       // ✅ FIX
            )
        }

        return try {
            repo.login(email.trim(), password)
        } catch (e: Exception) {

            val error = when (e) {
                is AppException -> e
                else -> AppException.UnknownException(
                    e.message ?: "Login failed"
                )
            }

            Result.Error(error)
        }
    }

    // 🔥 Google Login (FIXED)
    suspend fun googleLogin(token: String): Result<User> {

        if (token.isBlank()) {
            return Result.Error(
                AppException.UnknownException("Invalid Google token")   // ✅ FIX
            )
        }

        return try {
            repo.googleLogin(token)
        } catch (e: Exception) {

            val error = when (e) {
                is AppException -> e
                else -> AppException.UnknownException(
                    e.message ?: "Google login failed"
                )
            }

            Result.Error(error)
        }
    }
}