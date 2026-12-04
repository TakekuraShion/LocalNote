package jp.co.human.localnote

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation


@Composable
fun LoginScreen(onLogin: () -> Unit,onRegister: () -> Unit) {
    val loginId = rememberSaveable { mutableStateOf("") }
    val password = rememberSaveable { mutableStateOf("") }
    val message = rememberSaveable { mutableStateOf("") }

    ScreenFrame {
        Text("ログイン")

        TextField(
            value = loginId.value,
            onValueChange = { loginId.value = it },
            label = { Text("ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        TextField(
            value = password.value,
            onValueChange = { password.value = it },
            label = { Text("パスワード") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // ログインボタンに変更
        Button(onClick = {

            message.value = loginError(
                loginId.value.trim(),password.value
            )
            // loginError関数を使ってチェック
            if (message.value.isEmpty()) {
                password.value = ""
                onLogin()
            }
        }) {
            Text("ログイン")
        }

        // エラーメッセージや状態メッセージの表示
        Text(message.value)

        Button(onClick = {
            loginId.value = ""
            password.value = ""
            message.value = "" // クリア時についでにメッセージも消す
        }) {
            Text("クリア")
        }

        TextButton(onClick = onRegister) {
            Text("新規ユーザー登録")
        }
    }
}

