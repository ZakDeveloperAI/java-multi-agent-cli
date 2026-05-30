package com.zak.multiagent.tools.builtin;

import com.zak.multiagent.errors.ToolException;
import com.zak.multiagent.tools.Tool;
import com.zak.multiagent.tools.ToolInfo;

@ToolInfo(name = "calc", description = "Calcola un'espressione aritmetica (+ - * / e parentesi). Argomento: expression")
public class CalcTool implements Tool<CalcTool.Args, Double> {

    public record Args(String expression) {
    }

    @Override
    public Class<Args> argsType() {
        return Args.class;
    }

    @Override
    public Double run(Args args) {
        if (args.expression() == null || args.expression().isBlank()) {
            throw new ToolException("espressione vuota");
        }
        return new Parser(args.expression()).parse();
    }

    // discesa ricorsiva: + - * / e parentesi. Niente eval.
    private static final class Parser {
        private final String src;
        private int pos;

        Parser(String src) {
            this.src = src;
        }

        double parse() {
            double v = expression();
            skipSpaces();
            if (pos < src.length()) {
                throw new ToolException("carattere inatteso: " + src.charAt(pos));
            }
            return v;
        }

        private double expression() {
            double v = term();
            while (true) {
                skipSpaces();
                if (match('+')) {
                    v += term();
                } else if (match('-')) {
                    v -= term();
                } else {
                    return v;
                }
            }
        }

        private double term() {
            double v = factor();
            while (true) {
                skipSpaces();
                if (match('*')) {
                    v *= factor();
                } else if (match('/')) {
                    double d = factor();
                    if (d == 0) {
                        throw new ToolException("divisione per zero");
                    }
                    v /= d;
                } else {
                    return v;
                }
            }
        }

        private double factor() {
            skipSpaces();
            if (match('(')) {
                double v = expression();
                skipSpaces();
                if (!match(')')) {
                    throw new ToolException("parentesi non chiusa");
                }
                return v;
            }
            if (match('-')) {
                return -factor();
            }
            return number();
        }

        private double number() {
            skipSpaces();
            int start = pos;
            while (pos < src.length() && (Character.isDigit(src.charAt(pos)) || src.charAt(pos) == '.')) {
                pos++;
            }
            if (start == pos) {
                throw new ToolException("numero atteso in posizione " + pos);
            }
            try {
                return Double.parseDouble(src.substring(start, pos));
            } catch (NumberFormatException e) {
                throw new ToolException("numero non valido: " + src.substring(start, pos));
            }
        }

        private boolean match(char c) {
            if (pos < src.length() && src.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }

        private void skipSpaces() {
            while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) {
                pos++;
            }
        }
    }
}
