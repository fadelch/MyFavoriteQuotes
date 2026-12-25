package com.example.myfavoritequotes.landing

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myfavoritequotes.R
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityLaunchTest {

    @Test
    fun launchDisplaysHomeScreen() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.textViewTitle)).check(matches(isDisplayed()))
            onView(withId(R.id.buttonAddQuote)).check(matches(isDisplayed()))
        }
    }
}
