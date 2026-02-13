package com.unitask;

import com.unitask.db.Schema;
import com.unitask.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        Schema.init();
        new ConsoleUI().run();
    }
}
