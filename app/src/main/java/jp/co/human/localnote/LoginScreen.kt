package jp.co.human.localnote

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.launch


@Composable
fun LoginScreen(onLogin: (String) -> Unit,onRegister: () -> Unit) {
    val loginId = rememberSaveable { mutableStateOf("") }
    val password = rememberSaveable { mutableStateOf("") }
    val message = rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).userDao()}
    val scope = rememberCoroutineScope()
    val busy = remember { mutableStateOf(false)}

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
        Button(enabled = !busy.value,onClick = {
            // loginError関数を使ってチェック
            if (loginId.value.isBlank() || password.value.isBlank()) {
                message.value = "IDとパスワードを入力してください"
                return@Button
            }
            busy.value = true
            scope.launch{
                try{
                    val user = dao.findById(loginId.value.trim())
                    if(user != null && user.password == password.value){
                        password.value = ""
                        message.value = ""
                        onLogin(user.loginId)
                    }else {
                        message.value = "IDまたはパスワードが違います"
                    }

                }catch(e: androidx.sqlite.SQLiteException){
                    message.value = "DBの読み込みに失敗しました"
                }finally{
                    busy.value = false
                }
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

