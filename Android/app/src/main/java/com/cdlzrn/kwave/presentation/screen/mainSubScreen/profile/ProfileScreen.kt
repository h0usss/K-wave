package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.presentation.asset.PhoneRequiredPopup
import com.cdlzrn.kwave.presentation.asset.PostProductPopup
import com.cdlzrn.kwave.presentation.viewmodel.ProfileViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    navToProduct: (Long) -> Unit = {},
    navToSearch: () -> Unit = {},
    navToArtist: (Long) -> Unit = {},
    navToBack: () -> Unit = {},
    navToUserProfile: (Long) -> Unit = {},
    setShowOops: (Boolean) -> Unit = {},
    navToCreateOrLogin: () -> Unit = {},
    navToEditProfile: () -> Unit = {},
    navToPrivacy: () -> Unit = {},
    navToNotifications: () -> Unit = {},
    navToPostCreate: () -> Unit = {},
    navToProductCreate: () -> Unit = {},
    navToSellerProductDetail: (Long) -> Unit = {},
    setVisibleBottomBar: (Boolean) -> Unit = {},
    viewModel: ProfileViewModel = viewModel()
) {
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val productItems by viewModel.allProductState.collectAsStateWithLifecycle()
    val user = userState ?: return

    var showPostProductPopup by remember { mutableStateOf(false) }
    var showPhoneRequiredPopup by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        setVisibleBottomBar(true)
    }

    val isSeller = user.phone != null

    Box(modifier = Modifier.fillMaxSize()) {
        if (isSeller) {
            ProfileSellerForSelf(
                modifier = modifier,
                navToSearch = navToSearch,
                navToProduct = navToProduct,
                navToArtist = navToArtist,
                navToUserProfile = navToUserProfile,
                setShowOops = setShowOops,
                navToCreateOrLogin = navToCreateOrLogin,
                navToEditProfile = navToEditProfile,
                navToPrivacy = navToPrivacy,
                navToNotifications = navToNotifications,
                navToSellerProductDetail = navToSellerProductDetail,
                onPlusClick = { showPostProductPopup = true },
                viewModel = viewModel
            )
        } else {
            ProfileUserForSelf(
                modifier = modifier,
                navToSearch = navToSearch,
                navToArtist = navToArtist,
                navToUserProfile = navToUserProfile,
                setShowOops = setShowOops,
                navToCreateOrLogin = navToCreateOrLogin,
                navToEditProfile = navToEditProfile,
                navToPrivacy = navToPrivacy,
                navToNotifications = navToNotifications,
                onPlusClick = { showPostProductPopup = true },
                viewModel = viewModel
            )
        }

        PostProductPopup(
            show = showPostProductPopup,
            onDismiss = { showPostProductPopup = false },
            onPostClick = { navToPostCreate() },
            onProductClick = {
                if (user.phone != null) {
                    navToProductCreate()
                } else {
                    showPhoneRequiredPopup = true
                }
            }
        )

        PhoneRequiredPopup(
            show = showPhoneRequiredPopup,
            onDismiss = { showPhoneRequiredPopup = false },
            onCancelClick = { showPhoneRequiredPopup = false },
            onSpecifyClick = { navToEditProfile() }
        )
    }
}
