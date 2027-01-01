package com.aistudyos.app.presentation.profile

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudyos.app.core.common.models.Result
import com.aistudyos.app.domain.model.User
import com.aistudyos.app.domain.repository.AuthRepository
import com.aistudyos.app.presentation.auth.AuthActivity
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            _loading.value = true

            val result = authRepository.getMe()

            if (result is Result.Success) {
                _user.value = result.data
            }

            _loading.value = false
        }
    }

    fun logout(activity: Activity) {
        viewModelScope.launch {
            authRepository.logout()

            activity.startActivity(
                Intent(activity, AuthActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            )
        }
    }


    fun updateField(field: String, value: String) {
        viewModelScope.launch {

            _loading.value = true

            val result = when (field) {
                "name" -> authRepository.updateName(value)
                "email" -> authRepository.updateEmail(value)
                "phone" -> authRepository.updatePhone(value)
                "about" -> authRepository.updateAbout(value)
                else -> return@launch
            }

            if (result is Result.Success) {
                _user.value = result.data
            }

            _loading.value = false
        }
    }

    fun uploadImage(uri: Uri) {

        _loading.value = true

        MediaManager.get().upload(uri)
            .option("quality", "auto")
            .option("fetch_format", "auto")
            .unsigned("my_unsigned_upload")
            .callback(object : UploadCallback {

                override fun onStart(requestId: String?) {}

                override fun onProgress(
                    requestId: String?,
                    bytes: Long,
                    totalBytes: Long
                ) {
                    val progress = (bytes * 100 / totalBytes).toInt()
                    println("Upload Progress: $progress%")

                }

                override fun onSuccess(
                    requestId: String?,
                    resultData: Map<*, *>?
                ) {

                    val url = resultData?.get("secure_url") as? String

                    if (url != null) {
                        viewModelScope.launch {

                            val result = authRepository.updateAvatar(url)


                            if (result is Result.Success) {
                                _user.value = result.data
                            }

                            _loading.value = false
                        }
                    } else {
                        _loading.value = false
                    }
                }

                override fun onError(
                    requestId: String?,
                    error: ErrorInfo?
                ) {
                    println("Upload Error: ${error?.description}")
                    _loading.value = false
                    _message.value = error?.description ?: "Image upload failed"
                }

                override fun onReschedule(
                    requestId: String?,
                    error: ErrorInfo?
                ) {}
            })
            .dispatch()
    }
}