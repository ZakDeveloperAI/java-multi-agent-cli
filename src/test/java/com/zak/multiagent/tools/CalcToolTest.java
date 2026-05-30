package com.zak.multiagent.tools;

import com.zak.multiagent.errors.ToolException;
import com.zak.multiagent.tools.builtin.CalcTool;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalcToolTest {

    private final CalcTool tool = new CalcTool();

    @Test
    void sommaSemplice() {
        assertEquals(5.0, tool.run(new CalcTool.Args("2 + 3")));
    }

    @Test
    void precedenzaOperatori() {
        assertEquals(14.0, tool.run(new CalcTool.Args("2 + 3 * 4")));
    }

    @Test
    void parentesi() {
        assertEquals(20.0, tool.run(new CalcTool.Args("(2 + 3) * 4")));
    }

    @Test
    void unarioNegativo() {
        assertEquals(-5.0, tool.run(new CalcTool.Args("-5")));
    }

    @Test
    void divisionePerZeroRifiutata() {
        assertThrows(ToolException.class, () -> tool.run(new CalcTool.Args("1/0")));
    }

    @Test
    void espressioneVuotaRifiutata() {
        assertThrows(ToolException.class, () -> tool.run(new CalcTool.Args("")));
    }

    @Test
    void caratteriNonAmmessi() {
        assertThrows(ToolException.class, () -> tool.run(new CalcTool.Args("2 + a")));
    }
}
