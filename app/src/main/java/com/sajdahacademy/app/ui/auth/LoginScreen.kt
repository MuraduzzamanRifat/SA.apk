package com.sajdahacademy.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sajdahacademy.app.ui.components.LogoLockup

/* Student sign-in. Mirrors the web /login screen's behaviour:
   email + password, "forgot password" sends a reset link, errors
   shown inline in Bengali, button shows a spinner while submitting.
   No sign-up here — students are enrolled by admins, then receive
   credentials; the "ভর্তির আবেদন" link points them at the web
   enrollment form instead. */
@Composable
fun LoginScreen(vm: AuthViewModel = viewModel()) {
    val form by vm.form.collectAsStateWithLifecycle()
    var passwordVisible by remember { mutableStateOf(false) }

    Surface(color = MaterialTheme.colorScheme.background) {
        Box(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                LogoLockup(markHeight = 56.dp)

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "স্বাগতম",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        "আপনার ছাত্র পোর্টালে প্রবেশ করুন",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                OutlinedTextField(
                    value = form.email,
                    onValueChange = vm::onEmailChange,
                    label = { Text("ইমেইল ঠিকানা") },
                    leadingIcon = { Icon(Icons.Outlined.Mail, null) },
                    singleLine = true,
                    enabled = !form.submitting,
                    isError = form.error != null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = form.password,
                    onValueChange = vm::onPasswordChange,
                    label = { Text("পাসওয়ার্ড") },
                    leadingIcon = { Icon(Icons.Outlined.Lock, null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (passwordVisible) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখুন",
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !form.submitting,
                    isError = form.error != null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { vm.signIn() }),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (form.error != null) {
                    Text(
                        form.error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (form.resetSentTo != null) {
                    Text(
                        "যদি ${form.resetSentTo} দিয়ে কোনো অ্যাকাউন্ট থাকে, পাসওয়ার্ড রিসেট লিঙ্ক পাঠানো হয়েছে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Button(
                    onClick = vm::signIn,
                    enabled = !form.submitting,
                    // heightIn (not a fixed height) so the label/spinner
                    // still fits when the user has font scaling cranked up.
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                ) {
                    if (form.submitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Text("সাইন ইন", style = MaterialTheme.typography.labelLarge)
                    }
                }

                TextButton(onClick = vm::sendPasswordReset, enabled = !form.submitting) {
                    Text("পাসওয়ার্ড ভুলে গেছেন?")
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "ভর্তি হননি এখনো? sijdahacademy.com/enroll এ আবেদন করুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
