package com.project.momentum.presentation.editingaccount.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.project.momentum.R
import com.project.momentum.presentation.auth.models.NavEvent
import com.project.momentum.presentation.editingaccount.viewmodel.AccountInfo
import com.project.momentum.presentation.editingaccount.viewmodel.EditAccountFields
import com.project.momentum.presentation.editingaccount.viewmodel.EditAccountState
import com.project.momentum.presentation.editingaccount.viewmodel.EditAccountViewModel
import com.project.momentum.presentation.common.assets.CancelButton
import com.project.momentum.presentation.common.assets.ContinueButton
import com.project.momentum.presentation.common.assets.GlassTextField
import com.project.momentum.presentation.common.assets.TopBarTemplate
import com.project.momentum.presentation.common.common.LoadingOverlay
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme


@Composable
fun EditingAccountRoot(
    currentUserInfo: AccountInfo,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: EditAccountViewModel = hiltViewModel()
    val uiState = viewModel.state.collectAsState()

    val mediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            //TODO: сообщить что обтена выбора мб
            return@rememberLauncherForActivityResult
        }
        viewModel.updateProfilePhoto(uri)
    }

    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                NavEvent.NavigateToNextScreen -> onContinueClick()
                else -> onBackClick()
            }
        }
    }

    EditingAccountScreen(
        uiInfoState = uiState.value,
        userData = currentUserInfo,
        onLoginChange = { viewModel.updateLogin(it) },
        onEmailChange = { viewModel.updateEmail(it) },
        onPhoneChange = { viewModel.updatePhone(it) },
        onProfileClick = {
            mediaLauncher.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        },
        onBackClick = onBackClick,
        onContinueClick = {
            viewModel.next()
        },
        modifier = modifier
    )
}

@Composable
fun EditingAccountScreen(
    uiInfoState: EditAccountState,
    userData: AccountInfo,
    onLoginChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onProfileClick: () -> Unit,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val headLine: @Composable (String) -> Unit = {
        Text(
            text = it,
            style = AppTextStyles.Headlines,
            color = MaterialTheme.colorScheme.primary,
        )
    }

    @Composable
    fun EditTextField(
        title: String,
        value: String,
        onValueChange: (String) -> Unit,
        placeholder: String? = null,
        isError: Boolean = false,
        errorText: String? = null,
        keyboardOptions: KeyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next
        )
    ) {
        Text(
            text = title,
            style = AppTextStyles.SubHeadlines,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(bottom = dimensionResource(R.dimen.small_padding))
        )

        GlassTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier,
            placeholder = placeholder,
            isError = isError,
            errorText = errorText,
            keyboardOptions = keyboardOptions,
        )
    }

    if (uiInfoState is EditAccountState.Loading) {
        LoadingOverlay()
    } else
        TopBarTemplate(
            label = R.string.label_editing,
            onBackClick = onBackClick,
            modifier = modifier
        ) {


            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.medium_large_padding))
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable(onClick = onProfileClick)
                    ) {
                        if (uiInfoState.fields.profilePhotoURL == null) {
                            //                        Image(
                            //                            painter = painterResource(R.drawable.profile_image_small),
                            //                            contentDescription = null,
                            //                            modifier = Modifier
                            //                                .height(80.dp)
                            //                                .aspectRatio(1f)
                            //                                .align(Alignment.Center),
                            //                        )
                            if (userData.profilePhotoURL == null) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountCircle,
                                    contentDescription = stringResource(R.string.account_avatar),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .align(Alignment.Center)
                                )
                            } else {
                                AsyncImage(
                                    model = userData.profilePhotoURL,
                                    contentDescription = stringResource(R.string.account_avatar),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                )
                            }
                        } else {
                            AsyncImage(
                                model = uiInfoState.fields.profilePhotoURL,
                                contentDescription = stringResource(R.string.account_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(2.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
                headLine("Основное")
                HorizontalDivider(
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.medium_padding)),
                    thickness = dimensionResource(R.dimen.thickness_divider),
                    color = MaterialTheme.colorScheme.outline
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(state = rememberScrollState())
                        .padding(dimensionResource(R.dimen.medium_padding))
                ) {
                    EditTextField(
                        title = "Логин",
                        value = uiInfoState.fields.username ?: "",
                        onValueChange = onLoginChange,
                        placeholder = userData.username,
                        isError = uiInfoState.getErrorForUsername() != null,
                        errorText = handlingErrorEdit(uiInfoState, EditingFieldType.USERNAME)
                    )
                    EditTextField(
                        title = "Почта",
                        value = uiInfoState.fields.email ?: "",
                        onValueChange = onEmailChange,
                        placeholder = userData.email,
                        keyboardOptions = KeyboardOptions.Default.copy(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        isError = uiInfoState.getErrorForEmail() != null,
                        errorText = handlingErrorEdit(uiInfoState, EditingFieldType.EMAIL)
                    )
                    EditTextField(
                        title = "Телефон",
                        value = uiInfoState.fields.phone ?: "",
                        onValueChange = onPhoneChange,
                        placeholder = userData.phone,
                        keyboardOptions = KeyboardOptions.Default.copy(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done
                        ),
                        isError = uiInfoState.getErrorForPhone() != null,
                        errorText = handlingErrorEdit(uiInfoState, EditingFieldType.PHONE)
                    )
                }
//                Spacer(Modifier.weight(1f))
                Row(
                    Modifier.fillMaxWidth(),
//                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.medium_padding)
                    )
                ) {
                    CancelButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .height(dimensionResource(R.dimen.sub_button_size))
                            .weight(1f),
                    )
                    ContinueButton(
                        text = "Сохранить",
                        onClick = onContinueClick,
                        modifier = Modifier
                            .height(dimensionResource(R.dimen.sub_button_size))
                            .weight(1f)
                    )
                }
            }
        }

}

@Preview
@Composable
fun EditingAccountScreenPreview() = MomentumTheme {
    EditingAccountScreen(
        uiInfoState = EditAccountState.Content(EditAccountFields()),
        userData = AccountInfo("login", "email", "phone"),
        onLoginChange = {},
        onEmailChange = {},
        onPhoneChange = {},
        onProfileClick = {},
        onBackClick = {},
        onContinueClick = {}
    )
}
