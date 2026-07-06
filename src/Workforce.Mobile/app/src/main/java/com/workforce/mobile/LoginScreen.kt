package com.workforce.mobile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workforce.mobile.ui.components.WorkforcePrimaryButton
import com.workforce.mobile.ui.components.WorkforceScaffoldBackground
import com.workforce.mobile.ui.components.WorkforceScreenScaffold
import com.workforce.mobile.ui.design.WorkforceComponentDefaults
import com.workforce.mobile.ui.design.WorkforceSemanticColors
import com.workforce.mobile.ui.design.WorkforceTokens

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    bannerMessage: String? = null,
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    WorkforceScreenScaffold(
        modifier = Modifier.fillMaxSize(),
        background = WorkforceScaffoldBackground.Login,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = WorkforceTokens.Spacing.XL),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(WorkforceTokens.Radius.Large))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Engineering,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(48.dp),
                )
            }

            Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.XL))

            Text(
                text = "Saha Yönetimi",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = "USTA BAŞI",
                style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = WorkforceTokens.Spacing.XS),
            )

            if (bannerMessage != null) {
                Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.M))
                Text(
                    text = bannerMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.L),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.XS)) {
                    Text(
                        text = "Kullanıcı Adı",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = WorkforceTokens.Spacing.S),
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Kullanıcı adınızı girin", color = MaterialTheme.colorScheme.outline)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(WorkforceTokens.Radius.Small),
                        colors = WorkforceComponentDefaults.outlinedTextFieldColors(),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.XS)) {
                    Text(
                        text = "Şifre",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = WorkforceTokens.Spacing.S),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Şifrenizi girin", color = MaterialTheme.colorScheme.outline) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                            )
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(WorkforceTokens.Radius.Small),
                        colors = WorkforceComponentDefaults.outlinedTextFieldColors(),
                    )
                }

                Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.S))

                WorkforcePrimaryButton(
                    onClick = onLoginSuccess,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(WorkforceTokens.Spacing.S))
                    Text(text = "Giriş", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = WorkforceSemanticColors.statusApproved,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(WorkforceTokens.Spacing.XS))
                Text(
                    text = "Güvenli Bağlantı Aktif",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
