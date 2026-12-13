package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.security.BiometricAvailability
import com.example.data.security.BiometricHelper
import com.example.data.security.SecurityPreferences
import com.example.ui.theme.TasleemTheme

@Composable
fun LockScreen(
    biometricEnabled: Boolean,
    autoTriggerBiometric: Boolean = true,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { BiometricHelper.findFragmentActivity(context) }
    var bioAvailability by remember(context) { mutableStateOf(BiometricHelper.checkAvailability(context)) }
    var deviceCredAvailable by remember(context) { mutableStateOf(BiometricHelper.isDeviceCredentialAvailable(context)) }

    var accessKeyInput by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var hasAutoPrompted by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                bioAvailability = BiometricHelper.checkAvailability(context)
                deviceCredAvailable = BiometricHelper.isDeviceCredentialAvailable(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun triggerBiometric(useDeviceCredentialFallback: Boolean = false) {
        bioAvailability = BiometricHelper.checkAvailability(context)
        deviceCredAvailable = BiometricHelper.isDeviceCredentialAvailable(context)
        val canUseBio = bioAvailability == BiometricAvailability.Ready
        val canUsePin = useDeviceCredentialFallback && deviceCredAvailable
        if (activity != null &&
            activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) &&
            (canUseBio || canUsePin)
        ) {
            errorMessage = null
            statusMessage = if (canUseBio) {
                "Waiting for fingerprint or face unlock..."
            } else {
                "Waiting for device PIN or pattern..."
            }
            BiometricHelper.launchPrompt(
                activity = activity,
                title = "Unlock StudyXTasleem",
                subtitle = "Verify to open your study app",
                negativeText = "Use Key",
                allowDeviceCredential = canUsePin,
                onSuccess = {
                    statusMessage = null
                    onUnlocked()
                },
                onError = { msg ->
                    statusMessage = null
                    errorMessage = msg
                },
                onCancelled = {
                    statusMessage = "Cancelled. Tap Unlock above or enter key Ayangamer95."
                },
                onFallbackRequested = {
                    statusMessage = "Enter key Ayangamer95 below to unlock."
                }
            )
        } else {
            statusMessage = null
            errorMessage = when (bioAvailability) {
                BiometricAvailability.NotEnrolled -> "No fingerprint or face set up. Enter key Ayangamer95 below."
                BiometricAvailability.HardwareUnavailable -> "Sensor busy right now. Enter key Ayangamer95 below."
                BiometricAvailability.Unavailable -> "Biometrics unavailable. Enter key Ayangamer95 below."
                BiometricAvailability.Ready -> "Could not open prompt. Enter key Ayangamer95 below."
            }
        }
    }

    LaunchedEffect(biometricEnabled, bioAvailability, autoTriggerBiometric) {
        if (autoTriggerBiometric &&
            !hasAutoPrompted &&
            biometricEnabled &&
            bioAvailability == BiometricAvailability.Ready &&
            activity != null
        ) {
            kotlinx.coroutines.delay(250L)
            if (activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                hasAutoPrompted = true
                triggerBiometric()
            }
        }
    }

    fun submitAccessKey() {
        if (SecurityPreferences.verifyAccessKey(accessKeyInput)) {
            errorMessage = null
            statusMessage = null
            onUnlocked()
        } else {
            errorMessage = context.getString(R.string.lock_invalid_key_error)
        }
    }

    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, primary.copy(alpha = 0.25f)),
                modifier = Modifier.size(84.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.studyxtasleem_logo),
                    contentDescription = "StudyXTasleem app logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.lock_brand_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.lock_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (biometricEnabled) {
                        Button(
                            onClick = {
                                triggerBiometric(
                                    useDeviceCredentialFallback = bioAvailability != BiometricAvailability.Ready && deviceCredAvailable
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("lock_biometric_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    bioAvailability == BiometricAvailability.Ready -> stringResource(R.string.lock_biometric_button)
                                    deviceCredAvailable -> "Unlock with Device PIN"
                                    else -> "Use Access Key Below"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (bioAvailability == BiometricAvailability.NotEnrolled) {
                            OutlinedButton(
                                onClick = {
                                    if (!BiometricHelper.launchEnrollBiometrics(context)) {
                                        errorMessage = "Could not open device security settings."
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .testTag("lock_enroll_biometric_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.lock_biometric_enroll_button),
                                    color = primary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
                            Text(
                                text = "OR",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
                        }
                    }

                    AnimatedVisibility(visible = statusMessage != null) {
                        Text(
                            text = statusMessage.orEmpty(),
                            color = primary,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("lock_status_text")
                        )
                    }

                    OutlinedTextField(
                        value = accessKeyInput,
                        onValueChange = {
                            accessKeyInput = it
                            errorMessage = null
                        },
                        label = { Text(stringResource(R.string.lock_passkey_label)) },
                        placeholder = { Text(stringResource(R.string.lock_passkey_placeholder)) },
                        leadingIcon = {
                            Icon(Icons.Default.Key, contentDescription = null, tint = primary)
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { showKey = !showKey },
                                modifier = Modifier.testTag("lock_toggle_visibility")
                            ) {
                                Icon(
                                    imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Show or hide key"
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitAccessKey() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedLabelColor = primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lock_passkey_input")
                    )

                    AnimatedVisibility(visible = errorMessage != null) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("lock_error_text")
                        )
                    }

                    OutlinedButton(
                        onClick = { submitAccessKey() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lock_unlock_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, primary)
                    ) {
                        Icon(
                            Icons.Default.LockOpen,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.lock_unlock_button),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = primary
                        )
                    }
                }
            }

            Text(
                text = "Default Key: Ayangamer95 (You can turn off lock anytime in Profile Settings)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LockScreenPreview() {
    TasleemTheme {
        LockScreen(
            biometricEnabled = true,
            onUnlocked = {}
        )
    }
}
