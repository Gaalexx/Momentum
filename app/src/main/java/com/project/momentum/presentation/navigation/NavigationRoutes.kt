package com.project.momentum.presentation.navigation

import androidx.navigation3.runtime.NavKey
import com.project.momentum.presentation.contentcreation.models.MediaTypeToSend
import com.project.momentum.presentation.editingaccount.viewmodel.AccountInfo
import com.project.momentum.domain.friends.model.User
import kotlinx.serialization.Serializable

// Все маршруты - просто сериализуемые классы
@Serializable
sealed class
NavRoutes : NavKey {
    // Экраны без аргументов

    @Serializable
    data object NoInternetConnection : NavRoutes()

    @Serializable
    data object Camera : NavRoutes()

    @Serializable
    data object Recorder : NavRoutes()

    @Serializable
    data class ContentWatch(val post: Int) : NavRoutes()

    @Serializable
    data object Gallery : NavRoutes()

    @Serializable
    data object HiddenPosts : NavRoutes()

    @Serializable
    data object Friends : NavRoutes()

    @Serializable
    data object Premium : NavRoutes()

    @Serializable
    data object DeleteAccountCheckCode : NavRoutes()

    @Serializable
    data object DeleteAccountConfirmation : NavRoutes()

    @Serializable
    data object Welcome : NavRoutes()

    //Экраны регистрации
    @Serializable
    data object RegistrationLogin : NavRoutes()

    @Serializable
    data object RegistrationCode : NavRoutes()

    @Serializable
    data object RegistrationPassword : NavRoutes()

    //Экраны входа
    @Serializable
    data object AuthorizationLogin : NavRoutes()

    @Serializable
    data object AuthorizationCode : NavRoutes()

    @Serializable
    data object AuthorizationPassword : NavRoutes()

    @Serializable
    data object AuthorizationPasswordRecovery : NavRoutes()

    @Serializable
    data class EditAccount(val currentUserInfo: AccountInfo) : NavRoutes()

    // Экраны с аргументами
    @Serializable
    data class Account(val backTo: String) : NavRoutes()

    @Serializable
    data class FriendAccount(
        @Serializable(with = UserNavSerializer::class) val friend: User,
    ) : NavRoutes()

    @Serializable
    data class Settings(val backTo: String) : NavRoutes()


    @Serializable
    data class PreviewPhoto(
        val post: Int,
        val userId: String? = null
    ) : NavRoutes()

    @Serializable
    data class PreviewHiddenPhoto(
        val post: Int,
    ) : NavRoutes()

    @Serializable
    data class DeviceMedia(val uri: String, val mediaTypeToSend: MediaTypeToSend) : NavRoutes()
}