package com.xrosstools.idea.gef;

public interface RootBuildListener {
    default void preBuildRoot(){}
    default void postBuildRoot(){}
}
