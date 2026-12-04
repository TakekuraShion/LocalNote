package jp.co.human.localnote

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.co.human.localnote.ui.theme.LocalNoteTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LocalNoteTheme {
                App()
            }
        }
    }
}

@Composable
fun MainScreen(){
    val message = remember {
        mutableStateOf("こんにちは")
    }
    Column{
        Text(message.value)

        Button(onClick = {
            message.value = "押されました"
    })  {
            Text("押す")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    MainScreen()
}

@Composable
fun ScreenFrame(content: @Composable ColumnScope.() -> Unit){
    Column(
        Modifier.fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ){
        content()
    }
}

fun loginError(id:String,password: String): String{
    if(id.isBlank() || password.isBlank()){
        return "IDとパスワードを入力してください"
    }
    if(id != "student" || password != "practice123"){
        return "IDまたはパスワードが違います"
    }
    return ""
}

@Composable
fun App(){
    val nav = rememberNavController()
    val userId = rememberSaveable { mutableStateOf("") }
    NavHost(navController = nav, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLogin = { id ->
                    userId.value = id
                        nav.navigate("home") {
                            popUpTo("login"){ inclusive = true}
                        }
                },
                onRegister = { nav.navigate("register") }
            )
        }
        composable("register"){
            RegisterScreen(onDone = { nav.popBackStack() })
        }
        composable("home"){
            HomeScreen(onLogout = {
                userId.value = ""
                nav.navigate("login") {
                    popUpTo("home") { inclusive = true}
                }
            })
        }
    }
}

@Composable
fun HomeScreen(onLogout:() -> Unit){
    ScreenFrame{
        Text("ホーム")
        Button(onClick = onLogout){
            Text("ログアウト")
        }
    }
}

@Composable
fun DatabaseCheckScreen(){
    val context = LocalContext.current
    val db = remember { DbProvider.get(context) }
    val scope = rememberCoroutineScope()
    val result = remember { mutableStateOf(" ") }

    ScreenFrame {
        Button(onClick = {
            scope.launch{
                result.value = "登録件数：" + db.userDao().count()
            }
        }) { Text("DBを確認")}
        Text(result.value)
    }
}