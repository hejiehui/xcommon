package com.xrosstools.idea.gef.actions;

import javax.lang.model.element.Modifier;

public class ClassMember {
    public String name;
    public Modifier modifier;

    public ClassMember(String name, Modifier modifier) {
        this.name = name;
        this.modifier = modifier;
    }
}
