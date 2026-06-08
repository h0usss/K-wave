package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.presentation.viewmodel.ProfileViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    navToProduct: (Long) -> Unit = {},
    navToSearch: () -> Unit = {},
    navToBack: () -> Unit = {},
    navToUserProfile: (Long) -> Unit = {},
    setShowOops: (Boolean) -> Unit = {},
    navToCreateOrLogin: () -> Unit = {},
    navToEditProfile: () -> Unit = {},
    navToPrivacy: () -> Unit = {},
    navToNotifications: () -> Unit = {},
    setVisibleBottomBar: (Boolean) -> Unit = {},
    viewModel: ProfileViewModel = viewModel()
) {
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val productItems by viewModel.allProductState.collectAsStateWithLifecycle()
    val user = userState ?: return

    LaunchedEffect(Unit) {
        setVisibleBottomBar(true)
    }

    val isSeller = productItems.isNotEmpty()

    if (isSeller) {
        ProfileSellerForSelf(
            modifier = modifier,
            navToSearch = navToSearch,
            navToProduct = navToProduct,
            navToUserProfile = navToUserProfile,
            setShowOops = setShowOops,
            navToCreateOrLogin = navToCreateOrLogin,
            navToEditProfile = navToEditProfile,
            navToPrivacy = navToPrivacy,
            navToNotifications = navToNotifications,
            viewModel = viewModel
        )
    } else {
        ProfileUserForSelf(
            modifier = modifier,
            navToSearch = navToSearch,
            navToUserProfile = navToUserProfile,
            setShowOops = setShowOops,
            navToCreateOrLogin = navToCreateOrLogin,
            navToEditProfile = navToEditProfile,
            navToPrivacy = navToPrivacy,
            navToNotifications = navToNotifications,
            viewModel = viewModel
        )
    }
}
