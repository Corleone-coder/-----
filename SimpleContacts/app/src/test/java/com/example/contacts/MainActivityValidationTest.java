package com.example.contacts;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MainActivityValidationTest {

    @Test
    public void validChineseInput() {
        assertEquals(MainActivity.VALID, MainActivity.validateInput("张三", "13800138000"));
    }

    @Test
    public void emptyNameRejected() {
        assertEquals(MainActivity.ERR_NAME, MainActivity.validateInput("", "13800138000"));
    }

    @Test
    public void blankNameRejected() {
        assertEquals(MainActivity.ERR_NAME, MainActivity.validateInput("   ", "13800138000"));
    }

    @Test
    public void emptyPhoneRejected() {
        assertEquals(MainActivity.ERR_PHONE, MainActivity.validateInput("李四", ""));
    }

    @Test
    public void blankPhoneRejected() {
        assertEquals(MainActivity.ERR_PHONE, MainActivity.validateInput("李四", " \t "));
    }

    @Test
    public void surroundingSpacesAccepted() {
        assertEquals(MainActivity.VALID, MainActivity.validateInput("  王五  ", " 13900139000 "));
    }
}
