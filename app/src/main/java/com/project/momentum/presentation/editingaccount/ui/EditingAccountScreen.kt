package com.project.momentum.presentation.editingaccount.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.project.momentum.R
import com.project.momentum.presentation.auth.models.NavEvent
import com.project.momentum.presentation.common.assets.AppButton
import com.project.momentum.presentation.common.assets.FormScreen
import com.project.momentum.presentation.common.assets.GlassTextField
import com.project.momentum.presentation.common.common.LoadingOverlay
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.common.theme.PhonePreviews
import com.project.momentum.presentation.editingaccount.viewmodel.AccountInfo
import com.project.momentum.presentation.editingaccount.viewmodel.EditAccountFields
import com.project.momentum.presentation.editingaccount.viewmodel.EditAccountState
import com.project.momentum.presentation.editingaccount.viewmodel.EditAccountViewModel

@Composable
fun EditingAccountRoot(
    currentUserInfo: AccountInfo,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: EditAccountViewModel = hiltViewModel()
    val uiState = viewModel.state.collectAsStateWithLifecycle()

    val mediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let(viewModel::updateProfilePhoto)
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
        return
    }

    val photo = uiInfoState.fields.profilePhotoURL ?: userData.profilePhotoURL
    FormScreen(R.string.label_editing, onBackClick, modifier) {
        Box(
            modifier = Modifier.align(Alignment.CenterHorizontally)
                .padding(vertical = 16.dp)
                .fillMaxWidth(0.33f)
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center
        ) {
            if (photo == null) {
                Icon(
                    imageVector = Icons.Outlined.AccountCircle,
                    contentDescription = stringResource(R.string.account_avatar),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxSize(0.66f)
                )
            } else {
                AsyncImage(
                    model = photo,
                    contentDescription = stringResource(R.string.account_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Text(
            text = stringResource(R.string.edit_account_basic),
            style = AppTextStyles.Headlines,
            color = MaterialTheme.colorScheme.primary
        )
        HorizontalDivider(Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outline)
        EditTextField(
            title = stringResource(R.string.login),
            value = uiInfoState.fields.username ?: "",
            onValueChange = onLoginChange,
            placeholder = userData.username,
            isError = uiInfoState.getErrorForUsername() != null,
            errorText = handlingErrorEdit(uiInfoState, EditingFieldType.USERNAME)
        )
        EditTextField(
            title = stringResource(R.string.email),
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
            title = stringResource(R.string.auth_phone_label),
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
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBackClick,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.large,
                contentPadding = PaddingValues(8.dp)
            ) {
                Text(stringResource(R.string.button_cancel), textAlign = TextAlign.Center)
            }
            AppButton(
                text = stringResource(R.string.edit_account_save),
                onClick = onContinueClick,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                maxLines = Int.MAX_VALUE,
                contentPadding = PaddingValues(8.dp)
            )
        }
    }
}

@PhonePreviews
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
