package com.zak.multiagent.tools;

public interface Tool<A, R> {

    Class<A> argsType();

    R run(A args);
}
