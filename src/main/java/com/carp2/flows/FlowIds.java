package com.carp2.flows;

/** Все id шагов в одном месте. Удобно, чтобы не было опечаток в строках. */
public final class FlowIds {
    private FlowIds() {}

    public static final String IDLE               = "idle";
    public static final String START_MENU         = "start_menu";

    // Имя
    public static final String NAME_MENU          = "name_menu";
    public static final String NAME_SHOW          = "name_show";
    public static final String NAME_INPUT         = "name_input";

    // ТО
    public static final String TO_MENU            = "to_menu";
    public static final String TO_CHOOSE_REG      = "to_choose_reg";
    public static final String TO_DEPARTURE       = "to_departure";
    public static final String TO_RETURN          = "to_return";
    public static final String TO_TRAVEL_OUT      = "to_travel_out";
    public static final String TO_TRAVEL_BACK     = "to_travel_back";
    public static final String TO_CONFIRM         = "to_confirm";
    public static final String TO_DONE            = "to_done";
}