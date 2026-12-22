package com.example.contacts;

import android.content.Context;
import android.view.WindowManager;
import android.view.ViewGroup;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.contacts.dao.ContactDAO;
import com.example.contacts.model.Contact;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class MainActivityUiTest {
    private ContactDAO dao;
    private ActivityScenario<MainActivity> scenario;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        dao = new ContactDAO(context);
        for (Contact c : dao.queryAll()) {
            dao.delete(c.getId());
        }
        scenario = ActivityScenario.launch(MainActivity.class);
    }

    @After
    public void tearDown() {
        if (scenario != null) {
            scenario.close();
        }
        dao.close();
    }

    private static Matcher<androidx.test.espresso.Root> isToast() {
        return new TypeSafeMatcher<androidx.test.espresso.Root>() {
            @Override
            public void describeTo(Description description) {
                description.appendText("is a toast");
            }

            @Override
            protected boolean matchesSafely(androidx.test.espresso.Root root) {
                ViewGroup.LayoutParams params = root.getWindowLayoutParams().get();
                return params instanceof WindowManager.LayoutParams
                        && ((WindowManager.LayoutParams) params).type
                        == WindowManager.LayoutParams.TYPE_TOAST;
            }
        };
    }

    @Test
    public void emptyNameShowsHint() {
        onView(withId(R.id.et_phone)).perform(replaceText("13800138000"));
        onView(withId(R.id.btn_save)).perform(click(), closeSoftKeyboard());
        onView(withText(R.string.name_required)).inRoot(isToast()).check(matches(isDisplayed()));
    }

    @Test
    public void emptyPhoneShowsHint() {
        onView(withId(R.id.et_name)).perform(replaceText("李四"));
        onView(withId(R.id.btn_save)).perform(click(), closeSoftKeyboard());
        onView(withText(R.string.phone_required)).inRoot(isToast()).check(matches(isDisplayed()));
    }

    @Test
    public void saveContactShowsInList() {
        onView(withId(R.id.et_name)).perform(replaceText("张三"));
        onView(withId(R.id.et_phone)).perform(replaceText("13800138000"));
        onView(withId(R.id.et_email)).perform(replaceText("zs@test.com"));
        onView(withId(R.id.et_hobbies)).perform(replaceText("篮球、阅读"));
        onView(withId(R.id.btn_save)).perform(click(), closeSoftKeyboard());
        onView(withText("张三")).check(matches(isDisplayed()));
        onView(withText("篮球、阅读")).check(matches(ViewMatchers.withEffectiveVisibility(
                ViewMatchers.Visibility.VISIBLE)));
    }

    @Test
    public void deleteWithoutSelectionShowsHint() {
        onView(withId(R.id.btn_delete)).perform(click());
        onView(withText(R.string.select_first)).inRoot(isToast()).check(matches(isDisplayed()));
    }

    private void saveSample() {
        onView(withId(R.id.et_name)).perform(replaceText("王五"));
        onView(withId(R.id.et_phone)).perform(replaceText("13900139000"));
        onView(withId(R.id.btn_save)).perform(click(), closeSoftKeyboard());
    }

    @Test
    public void cancelDeleteKeepsContact() {
        saveSample();
        onView(withText("王五")).perform(click());
        onView(withId(R.id.btn_delete)).perform(click());
        onView(withText(R.string.delete_cancel)).perform(click());
        onView(withText("王五")).check(matches(isDisplayed()));
    }

    @Test
    public void confirmDeleteRemovesContact() {
        saveSample();
        onView(withText("王五")).perform(click());
        onView(withId(R.id.btn_delete)).perform(click());
        onView(withText(R.string.delete_confirm)).perform(click());
        onView(withText(R.string.empty_list)).check(matches(isDisplayed()));
    }
}
