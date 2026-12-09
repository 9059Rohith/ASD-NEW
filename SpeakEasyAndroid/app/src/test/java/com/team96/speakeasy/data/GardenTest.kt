package com.team96.speakeasy.data

import com.team96.speakeasy.viewmodel.*
import org.junit.Assert.*
import org.junit.Test

class GardenTest {
    private val valid = SpeechResult(scorable=true,accuracy=81.0,evaluationReceipt="example")
    @Test fun validReceiptRequired() {
        assertTrue(valid.verified())
        assertFalse(valid.copy(evaluationReceipt=null).verified())
        assertFalse(valid.copy(evaluationReceipt=" ").verified())
    }
    @Test fun missingScoreIsNotZero() {
        assertFalse(valid.copy(accuracy=null).verified())
        assertTrue(valid.copy(accuracy=0.0).verified())
    }
    @Test fun badScoreRejected() {
        for(value in listOf(-0.01,100.01,Double.NaN,Double.POSITIVE_INFINITY))
            assertFalse(valid.copy(accuracy=value).verified())
    }
    @Test fun conflictingSpeechResponseRejected() {
        assertFalse(valid.copy(error="unsupported").verified())
        assertFalse(valid.copy(scorable=false).verified())
    }
    @Test fun signUpRules() {
        assertTrue(strong("Garden!123"))
        for(value in listOf("abc","Allletters","Garden1234","garden!123","GARDEN!123","Garden!123 ","Garden!123"+"அ".repeat(30)))
            assertFalse(strong(value))
    }
}
