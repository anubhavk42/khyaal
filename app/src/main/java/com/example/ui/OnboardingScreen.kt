package com.example.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.DynamicStatusBarIcons
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    viewModel: KhyaalViewModel,
    onFinishOnboarding: () -> Unit
) {
    DynamicStatusBarIcons(useDarkIcons = true) // Onboarding has light background

    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    val slides = listOf(
        OnboardingSlideData(
            title = "One place for your parents' care",
            description = "Medications, doctors, and updates shared with the family.",
            imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuD9GZbwSpGgA0tQQ465Y0rjxyKtmW79DbLXl30hTe8EcFW6qBcjMZo32lVHzIR4xT0jLPEI0M0rdYQhjhc-qjjRsg7jx_vC3Vv81rmugVCQ8VQN2ZH2aPGwARBbWDyDSBH0Ab5CWTWsxaiAbFIkiZvpRROkTQk5cUZee3JO5n4oBOx5ubLwQOCWeZZbxEpBEpNs4FvxNcuVYBrsXUfwdi6NzrV1TkxWKjXLMVTCgjXvMh9c1jwn8qEoHMb_jK6onNPqA-DlAwx3-tqQ",
            chipLabel = "Care",
            chipIcon = Icons.Rounded.Favorite
        ),
        OnboardingSlideData(
            title = "Never miss a dose",
            description = "Simple reminders for parents and automatic visibility for family.",
            imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDJEfwp-DQaE3y6WHY6rs2PZVI691vrBvVslHd7xjCZsFxGfC43xHxzAZzGJ8Rr64R2dvZtxLZB0crq52nmJXN8PRClUahUJ25o88OCNqmb_ezIy7m-xUzcZP0KWPuQZ5hC_X1QbRAH0f13ztnScQsiFZW90YR3OhWFAGpJTMlNZq6gVO7pETyrK3yi0ystiQ3AcAtM6ngJO886mXIiSp17d-WnbRIy3ALIhY5T12tBw3lcp4XhmfqPQdszUJdhjaVm-fLs2ciWNAMb",
            chipLabel = "Family",
            chipIcon = Icons.Rounded.Group
        ),
        OnboardingSlideData(
            title = "Everyone sees the same picture",
            description = "Siblings near or far staying in the loop.",
            imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDorwsBFTE6SfGocn4vL-B87e0jmIjV_tcx4-Csj4Q-a3fHSRo_se5iTV41vkU_VegVSAh40Q5AC1vWdItUmdcREfUFdZ8Z9YkQ5HWJW-U7Yp9oyaZKXbxWvNln1J-O6_bICuU-tU8WMM-q90sT7jhsSX12OFXh_3Qa76eBNvbZG9oCIzqrMR-dk9EIqQBPWS0r6YmqHosmhEfJ-TkAC7PMN9Rkco2BDkStdniz1oKUlwn27lfzXPkJYeLeFHx4TkMaplTeJ6S-buFT",
            chipLabel = "Connected",
            chipIcon = Icons.Rounded.Group
        )
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Khyaal",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clickable {
                            viewModel.completeOnboarding()
                            onFinishOnboarding()
                        }
                        .padding(8.dp)
                        .testTag("skip_button")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val slide = slides[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(280.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = slide.imageUrl,
                            contentDescription = slide.title,
                            modifier = Modifier
                                .size(240.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        // Decorative tag chip
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset(y = (-8).dp)
                                .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = slide.chipIcon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = slide.chipLabel,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Pagination Dots & CTA Buttons Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Page indicator dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        val isSelected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(
                                    width = if (isSelected) 24.dp else 8.dp,
                                    height = 8.dp
                                )
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                }

                // Call to Action
                Button(
                    onClick = {
                        if (pagerState.currentPage < 2) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            viewModel.completeOnboarding()
                            onFinishOnboarding()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("onboarding_next_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(32.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (pagerState.currentPage == 2) "Get Started" else "Next",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 18.sp, color = Color.White)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

data class OnboardingSlideData(
    val title: String,
    val description: String,
    val imageUrl: String,
    val chipLabel: String,
    val chipIcon: androidx.compose.ui.graphics.vector.ImageVector
)
