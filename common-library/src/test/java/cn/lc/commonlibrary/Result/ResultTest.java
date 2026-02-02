package cn.lc.commonlibrary.Result;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    @Test
    void success_setsCodeMessageAndData() {
        Result<String> result = Result.success("ok");
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("ok", result.getData());
    }

    @Test
    void fail_allowsCustomMessage() {
        Result<Void> result = Result.fail(ResultCode.INVALID_PARAM, "bad");
        assertEquals(400, result.getCode());
        assertEquals("bad", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void error_allowsCustomCode() {
        Result<Void> result = Result.error(503, "service unavailable");
        assertEquals(503, result.getCode());
        assertEquals("service unavailable", result.getMessage());
        assertNull(result.getData());
    }
}

