package org.delcom.pam_ifs23033_proyek1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import org.delcom.pam_ifs23033_proyek1.ui.UIApp
import org.delcom.pam_ifs23033_proyek1.ui.theme.DelcomTheme
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthViewModel
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val assetViewModel: AssetViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DelcomTheme {
                UIApp(
                    assetViewModel = assetViewModel,
                    authViewModel = authViewModel
                )
            }
        }
    }
}