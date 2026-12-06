#ifndef DATAREFS_Z_737_H_
#define DATAREFS_Z_737_H_

#define Z737_FMC_LINES 6

// global vars

extern XPLMDataRef z737_plugin_status;
extern XPLMPluginID z737_PluginId;

// z737/systems/afds/...
extern XPLMDataRef z737_fdA_status;
extern XPLMDataRef z737_fdB_status;
extern XPLMDataRef z737_CMD_A;
extern XPLMDataRef z737_CMD_B;
extern XPLMDataRef z737_A_PITCH;
extern XPLMDataRef z737_B_PITCH;
extern XPLMDataRef z737_A_ROLL;
extern XPLMDataRef z737_B_ROLL;

// z737/systems/PFD/...
extern XPLMDataRef z737_MCPSPD_mode;
extern XPLMDataRef z737_FMCSPD_mode;
extern XPLMDataRef z737_RETARD_mode;
extern XPLMDataRef z737_THRHLD_mode;
extern XPLMDataRef z737_LNAVARMED_mode;
extern XPLMDataRef z737_VORLOCARMED_mode;
extern XPLMDataRef z737_PITCHSPD_mode;
extern XPLMDataRef z737_ALTHLD_mode;
extern XPLMDataRef z737_VSARMED_mode;
extern XPLMDataRef z737_VS_mode;
extern XPLMDataRef z737_VNAVALT_mode;
extern XPLMDataRef z737_VNAVPATH_mode;
extern XPLMDataRef z737_VNAVSPD_mode;
extern XPLMDataRef z737_GSARMED_mode;
extern XPLMDataRef z737_GS_mode;
extern XPLMDataRef z737_FLAREARMED_mode;
extern XPLMDataRef z737_FLARE_mode;
extern XPLMDataRef z737_TOGA_mode;
extern XPLMDataRef z737_LNAV_mode;
extern XPLMDataRef z737_HDG_mode;
extern XPLMDataRef z737_VORLOC_mode;
extern XPLMDataRef z737_N1_mode;
extern XPLMDataRef z737_PFD_pwr;

// z737/systems/athr/...
extern XPLMDataRef z737_ATHR_armed;
extern XPLMDataRef z737_lvlchange;

// z737/systems/eec/...
extern XPLMDataRef z737_N1_phase;
extern XPLMDataRef z737_N1_limit_eng1;
extern XPLMDataRef z737_N1_limit_eng2;

// z737/systems/electrics/...
extern XPLMDataRef z737_stby_pwr;

//mcp st

extern XPLMDataRef z737_MCPSPD_spd;
extern XPLMDataRef z737_HDG_magnhdg;
extern XPLMDataRef z737_ALTHLD_baroalt;
extern XPLMDataRef z737_VS_vvi;

extern XPLMDataRef z737_left_fixed_land_light_switch;
extern XPLMDataRef z737_right_fixed_land_light_switch;
extern XPLMDataRef z737_left_retr_land_light_switch;
extern XPLMDataRef z737_rigth_retr_land_light_switch;
extern XPLMDataRef z737_taxi_light_switch;
extern XPLMDataRef z737_left_turnoff_light_switch;
extern XPLMDataRef z737_right_turnoff_light_switch;
extern XPLMDataRef z737_position_light_switch;
extern XPLMDataRef z737_beacon_light_switch;

// EFIS
extern XPLMDataRef z737_efis0_nd_range_enum;
extern XPLMDataRef z737_efis0_FPV;
extern XPLMDataRef z737_efis0_MTR;
extern XPLMDataRef z737_efis0_TFC;
extern XPLMDataRef z737_efis0_CTR;
extern XPLMDataRef z737_efis0_WXR;
extern XPLMDataRef z737_efis0_STA;
extern XPLMDataRef z737_efis0_WPT;
extern XPLMDataRef z737_efis0_ARPT;
extern XPLMDataRef z737_efis0_DATA;
extern XPLMDataRef z737_efis0_POS;
extern XPLMDataRef z737_efis0_TERR;
extern XPLMDataRef z737_efis0_DH_source;
extern XPLMDataRef z737_efis0_DH_value;
            
extern XPLMDataRef z737_efis1_nd_range_enum;
extern XPLMDataRef z737_efis1_FPV;
extern XPLMDataRef z737_efis1_MTR;
extern XPLMDataRef z737_efis1_TFC;
extern XPLMDataRef z737_efis1_CTR;
extern XPLMDataRef z737_efis1_WXR;
extern XPLMDataRef z737_efis1_STA;
extern XPLMDataRef z737_efis1_WPT;
extern XPLMDataRef z737_efis1_ARPT;
extern XPLMDataRef z737_efis1_DATA;
extern XPLMDataRef z737_efis1_POS;
extern XPLMDataRef z737_efis1_TERR;
extern XPLMDataRef z737_efis1_DH_source;
extern XPLMDataRef z737_efis1_DH_value;

/*
 * CDU 1
 */
extern XPLMDataRef z737_fmc1_title_white;
extern XPLMDataRef z737_fmc1_title_small;
extern XPLMDataRef z737_fmc1_title_inverted;
extern XPLMDataRef z737_fmc1_title_magenta;
extern XPLMDataRef z737_fmc1_title_green;

extern XPLMDataRef z737_fmc1_label_white[Z737_FMC_LINES];
extern XPLMDataRef z737_fmc1_content_white[Z737_FMC_LINES];
extern XPLMDataRef z737_fmc1_content_small[Z737_FMC_LINES];
extern XPLMDataRef z737_fmc1_content_inverted[Z737_FMC_LINES];
extern XPLMDataRef z737_fmc1_content_green[Z737_FMC_LINES];
extern XPLMDataRef z737_fmc1_content_magenta[Z737_FMC_LINES];

extern XPLMDataRef z737_fmc1_scratch_white;
extern XPLMDataRef z737_fmc1_scratch_inverted;

extern XPLMDataRef z737_fmc_exec_lights;       // laminar/B738/indicators/fmc_exec_lights
extern XPLMDataRef z737_fms_exec_light_pilot;  // laminar/B738/indicators/fms_exec_light_pilot

extern XPLMDataRef z737_fmc_message;      // laminar/B738/fmc/fmc_message
extern XPLMDataRef z737_fmc_message_warn; // laminar/B738/fmc/fmc_message_warn

/*
 *  CDU2
 */
extern XPLMDataRef z737_fmc2_title_white;
extern XPLMDataRef z737_fmc2_title_small;
extern XPLMDataRef z737_fmc2_title_inverted;
extern XPLMDataRef z737_fmc2_title_magenta;
extern XPLMDataRef z737_fmc2_title_green;

extern XPLMDataRef z737_fmc2_label_white[Z737_FMC_LINES];
extern XPLMDataRef z737_fmc2_content_white[Z737_FMC_LINES];
extern XPLMDataRef z737_fmc2_content_small[Z737_FMC_LINES];
extern XPLMDataRef z737_fmc2_content_inverted[Z737_FMC_LINES];
extern XPLMDataRef z737_fmc2_content_green[Z737_FMC_LINES];
extern XPLMDataRef z737_fmc2_content_magenta[Z737_FMC_LINES];

extern XPLMDataRef z737_fmc2_scratch_white;
extern XPLMDataRef z737_fmc2_scratch_inverted;

extern XPLMDataRef z737_fmc_exec_lights_fo;     // laminar/B738/indicators/fmc_exec_lights_fo
extern XPLMDataRef z737_fms_exec_light_copilot; // laminar/B738/indicators/fms_exec_light_copilot

/*
 * FMS
 */
extern XPLMDataRef z737_fms_legs;           // laminar/B738/fms/legs [String]
extern XPLMDataRef z737_fms_legs_lat;       // laminar/B738/fms/legs_lat float[128]
extern XPLMDataRef z737_fms_legs_lon;       // laminar/B738/fms/legs_lon float[128]
extern XPLMDataRef z737_fms_legs_alt_calc;  // laminar/B738/fms/legs_alt_calc float[128]
extern XPLMDataRef z737_fms_legs_alt_rest1; // laminar/B738/fms/legs_alt_rest1 float[128]
extern XPLMDataRef z737_fms_legs_spd;       // laminar/B738/fms/legs_spd float[128]
extern XPLMDataRef z737_fms_num_of_wpts;    // laminar/B738/fms/num_of_wpts float
extern XPLMDataRef z737_fms_legs_step_ctr;  // laminar/B738/fms/legs_step_ctr float

/*
 * MCP Autopilot, Autothrottle
 */
extern XPLMDataRef z737_ap_airspeed;             //   laminar/B738/autopilot/airspeed
extern XPLMDataRef z737_ap_airspeed_mach;        // laminar/B738/autopilot/airspeed_mach
extern XPLMDataRef z737_ap_altitude;             // laminar/B738/autopilot/altitude
extern XPLMDataRef z737_ap_altitude_mode;        // laminar/B738/autopilot/altitude_mode
extern XPLMDataRef z737_ap_altitude_mode2;       // laminar/B738/autopilot/altitude_mode2
extern XPLMDataRef z737_ap_alt_acq_pfd;          // laminar/B738/autopilot/alt_acq_pfd
extern XPLMDataRef z737_ap_alt_disagree;         // laminar/B738/autopilot/alt_disagree
extern XPLMDataRef z737_ap_alt_hld_pos;          // laminar/B738/autopilot/alt_hld_pos
extern XPLMDataRef z737_ap_alt_hld_status;       // laminar/B738/autopilot/alt_hld_status
extern XPLMDataRef z737_ap_alt_interv_pos;       // laminar/B738/autopilot/alt_interv_pos
extern XPLMDataRef z737_ap_alt_mode_pfd;         // laminar/B738/autopilot/alt_mode_pfd
extern XPLMDataRef z737_ap_app_pos;              // laminar/B738/autopilot/app_pos
extern XPLMDataRef z737_ap_app_status;           // laminar/B738/autopilot/app_status
extern XPLMDataRef z737_ap_ap_goaround;          // laminar/B738/autopilot/ap_goaround
extern XPLMDataRef z737_ap_ap_vvi_pos;           // laminar/B738/autopilot/ap_vvi_pos
extern XPLMDataRef z737_ap_ap_warn;              // laminar/B738/autopilot/ap_warn
extern XPLMDataRef z737_ap_autoland_status;      // laminar/B738/autopilot/autoland_status
extern XPLMDataRef z737_ap_autopilot_source;     // laminar/B738/autopilot/autopilot_source
extern XPLMDataRef z737_ap_autothrottle_arm_pos; // laminar/B738/autopilot/autothrottle_arm_pos
extern XPLMDataRef z737_ap_autothrottle_on_pfd;  // laminar/B738/autopilot/autothrottle_on_pfd
extern XPLMDataRef z737_ap_autothrottle_pfd;     // laminar/B738/autopilot/autothrottle_pfd
extern XPLMDataRef z737_ap_autothrottle_status;  // laminar/B738/autopilot/autothrottle_status
extern XPLMDataRef z737_ap_bank_angle_pos;       // laminar/B738/autopilot/bank_angle_pos
extern XPLMDataRef z737_ap_blink;                // laminar/B738/autopilot/blink
extern XPLMDataRef z737_ap_change_over_pos;      // laminar/B738/autopilot/change_over_pos
extern XPLMDataRef z737_ap_cmd_a_pos;            // laminar/B738/autopilot/cmd_a_pos
extern XPLMDataRef z737_ap_cmd_a_status;         // laminar/B738/autopilot/cmd_a_status
extern XPLMDataRef z737_ap_cmd_b_pos;            // laminar/B738/autopilot/cmd_b_pos
extern XPLMDataRef z737_ap_cmd_b_status;         // laminar/B738/autopilot/cmd_b_status
extern XPLMDataRef z737_ap_course_copilot;       // laminar/B738/autopilot/course_copilot
extern XPLMDataRef z737_ap_course_pilot;         // laminar/B738/autopilot/course_pilot
extern XPLMDataRef z737_ap_cws_a_pos;            // laminar/B738/autopilot/cws_a_pos
extern XPLMDataRef z737_ap_cws_a_status;         // laminar/B738/autopilot/cws_a_status
extern XPLMDataRef z737_ap_cws_b_pos;            // laminar/B738/autopilot/cws_b_pos
extern XPLMDataRef z737_ap_cws_b_status;         // laminar/B738/autopilot/cws_b_status
extern XPLMDataRef z737_ap_cws_p_status;         // laminar/B738/autopilot/cws_p_status
extern XPLMDataRef z737_ap_cws_r_status;         // laminar/B738/autopilot/cws_r_status
extern XPLMDataRef z737_ap_cws_status;           //  laminar/B738/autopilot/cws_status
extern XPLMDataRef z737_ap_dev_alt_alert;        // laminar/B738/autopilot/dev_alt_alert
extern XPLMDataRef z737_ap_disconnect_button;    // laminar/B738/autopilot/disconnect_button
extern XPLMDataRef z737_ap_disconnect_pos;       // laminar/B738/autopilot/disconnect_pos
extern XPLMDataRef z737_ap_fac_horizont;         // laminar/B738/autopilot/fac_horizont
extern XPLMDataRef z737_ap_fd_goaround;          // laminar/B738/autopilot/fd_goaround
extern XPLMDataRef z737_ap_fd_pitch_copilot_show;  // laminar/B738/autopilot/fd_pitch_copilot_show
extern XPLMDataRef z737_ap_fd_pitch_pilot_show;    // laminar/B738/autopilot/fd_pitch_pilot_show
extern XPLMDataRef z737_ap_fd_roll_copilot_show;   // laminar/B738/autopilot/fd_roll_copilot_show
extern XPLMDataRef z737_ap_fd_roll_pilot_show;     // laminar/B738/autopilot/fd_roll_pilot_show
extern XPLMDataRef z737_ap_flare_status;           // laminar/B738/autopilot/flare_status
extern XPLMDataRef z737_ap_flight_director_fo_pos; // laminar/B738/autopilot/flight_director_fo_pos
extern XPLMDataRef z737_ap_flight_director_pos;    // laminar/B738/autopilot/flight_director_pos
extern XPLMDataRef z737_ap_flight_direct_on;       // laminar/B738/autopilot/flight_direct_on
extern XPLMDataRef z737_ap_fmc_approach_alt;       // laminar/B738/autopilot/fmc_approach_alt
extern XPLMDataRef z737_ap_fmc_climb_r_alt1;       // laminar/B738/autopilot/fmc_climb_r_alt1
extern XPLMDataRef z737_ap_fmc_climb_r_alt2;       // laminar/B738/autopilot/fmc_climb_r_alt2
extern XPLMDataRef z737_ap_fmc_climb_r_speed1;     // laminar/B738/autopilot/fmc_climb_r_speed1
extern XPLMDataRef z737_ap_fmc_climb_r_speed2;     // laminar/B738/autopilot/fmc_climb_r_speed2
extern XPLMDataRef z737_ap_fmc_climb_speed;        // laminar/B738/autopilot/fmc_climb_speed
extern XPLMDataRef z737_ap_fmc_climb_speed_l;      // laminar/B738/autopilot/fmc_climb_speed_l
extern XPLMDataRef z737_ap_fmc_climb_speed_mach;   // laminar/B738/autopilot/fmc_climb_speed_mach
extern XPLMDataRef z737_ap_fmc_cruise_alt;         // laminar/B738/autopilot/fmc_cruise_alt
extern XPLMDataRef z737_ap_fmc_cruise_speed;       // laminar/B738/autopilot/fmc_cruise_speed
extern XPLMDataRef z737_ap_fmc_cruise_speed_mach;  // laminar/B738/autopilot/fmc_cruise_speed_mach
extern XPLMDataRef z737_ap_fmc_descent_alt;        // laminar/B738/autopilot/fmc_descent_alt
extern XPLMDataRef z737_ap_fmc_descent_now;        // laminar/B738/autopilot/fmc_descent_now
extern XPLMDataRef z737_ap_fmc_descent_r_alt1;     // laminar/B738/autopilot/fmc_descent_r_alt1
extern XPLMDataRef z737_ap_fmc_descent_r_alt2;     // laminar/B738/autopilot/fmc_descent_r_alt2
extern XPLMDataRef z737_ap_fmc_descent_r_speed1;   // laminar/B738/autopilot/fmc_descent_r_speed1
extern XPLMDataRef z737_ap_fmc_descent_r_speed2;   // laminar/B738/autopilot/fmc_descent_r_speed2
extern XPLMDataRef z737_ap_fmc_descent_speed;      // laminar/B738/autopilot/fmc_descent_speed
extern XPLMDataRef z737_ap_fmc_descent_speed_mach; // laminar/B738/autopilot/fmc_descent_speed_mach
extern XPLMDataRef z737_ap_fmc_mode;               // laminar/B738/autopilot/fmc_mode
extern XPLMDataRef z737_ap_fmc_spd_pfd;            // laminar/B738/autopilot/fmc_spd_pfd
extern XPLMDataRef z737_ap_fmc_speed;              // laminar/B738/autopilot/fmc_speed
extern XPLMDataRef z737_ap_fmc_was_on_cruise;      // laminar/B738/autopilot/fmc_was_on_cruise
extern XPLMDataRef z737_ap_ga_pfd;                 // laminar/B738/autopilot/ga_pfd
extern XPLMDataRef z737_ap_gps_horizont;           // laminar/B738/autopilot/gps_horizont
extern XPLMDataRef z737_ap_gs_armed_pfd;           // laminar/B738/autopilot/gs_armed_pfd
extern XPLMDataRef z737_ap_hdg_mode_pfd;           // laminar/B738/autopilot/hdg_mode_pfd
extern XPLMDataRef z737_ap_hdg_sel_pos;            // laminar/B738/autopilot/hdg_sel_pos
extern XPLMDataRef z737_ap_hdg_sel_status;         // laminar/B738/autopilot/hdg_sel_status
extern XPLMDataRef z737_ap_heading_mode;           // laminar/B738/autopilot/heading_mode
extern XPLMDataRef z737_ap_hnav_armed;             // laminar/B738/autopilot/hnav_armed
extern XPLMDataRef z737_ap_ias_disagree;           // laminar/B738/autopilot/ias_disagree
extern XPLMDataRef z737_ap_ils_pointer_disable;    // laminar/B738/autopilot/ils_pointer_disable
extern XPLMDataRef z737_ap_kts_disable;            // laminar/B738/autopilot/kts_disable
extern XPLMDataRef z737_ap_left_at_diseng_pos;     // laminar/B738/autopilot/left_at_diseng_pos
extern XPLMDataRef z737_ap_left_toga_pos;          // laminar/B738/autopilot/left_toga_pos
extern XPLMDataRef z737_ap_lnav_ap_wca;            // laminar/B738/autopilot/lnav_ap_wca
extern XPLMDataRef z737_ap_lnav_engaged;           // laminar/B738/autopilot/lnav_engaged
extern XPLMDataRef z737_ap_lnav_pos;               // laminar/B738/autopilot/lnav_pos
extern XPLMDataRef z737_ap_lnav_status;            // laminar/B738/autopilot/lnav_status
extern XPLMDataRef z737_ap_lnav_status2;           // laminar/B738/autopilot/lnav_status2
extern XPLMDataRef z737_ap_lock_throttle;          // laminar/B738/autopilot/lock_throttle
extern XPLMDataRef z737_ap_lvl_chg_mode;           // laminar/B738/autopilot/lvl_chg_mode
extern XPLMDataRef z737_ap_lvl_chg_pos;            // laminar/B738/autopilot/lvl_chg_pos
extern XPLMDataRef z737_ap_lvl_chg_status;         // laminar/B738/autopilot/lvl_chg_status
extern XPLMDataRef z737_ap_mach_disable;           // laminar/B738/autopilot/mach_disable
extern XPLMDataRef z737_ap_master_capt_status;     // laminar/B738/autopilot/master_capt_status
extern XPLMDataRef z737_ap_master_fo_status;       // laminar/B738/autopilot/master_fo_status
extern XPLMDataRef z737_ap_mcp_alt_dial;           // laminar/B738/autopilot/mcp_alt_dial
extern XPLMDataRef z737_ap_mcp_alt_dial2;          // laminar/B738/autopilot/mcp_alt_dial2
extern XPLMDataRef z737_ap_mcp_alt_dial2_fo;       // laminar/B738/autopilot/mcp_alt_dial2_fo
extern XPLMDataRef z737_ap_mcp_hdg_dial;           // laminar/B738/autopilot/mcp_hdg_dial
extern XPLMDataRef z737_ap_mcp_speed_dial_kts;     // laminar/B738/autopilot/mcp_speed_dial_kts
extern XPLMDataRef z737_ap_mcp_speed_dial_kts2;    // laminar/B738/autopilot/mcp_speed_dial_kts2
extern XPLMDataRef z737_ap_mcp_speed_dial_kts2_fo; // laminar/B738/autopilot/mcp_speed_dial_kts2_fo
extern XPLMDataRef z737_ap_mcp_speed_dial_kts_mach; // laminar/B738/autopilot/mcp_speed_dial_kts_mach
extern XPLMDataRef z737_ap_n1_pfd;                  // laminar/B738/autopilot/n1_pfd
extern XPLMDataRef z737_ap_n1_pos;                  // laminar/B738/autopilot/n1_pos
extern XPLMDataRef z737_ap_n1_status;               // laminar/B738/autopilot/n1_status
extern XPLMDataRef z737_ap_pfd_alt_mode;            // laminar/B738/autopilot/pfd_alt_mode
extern XPLMDataRef z737_ap_pfd_alt_mode_arm;        // laminar/B738/autopilot/pfd_alt_mode_arm
extern XPLMDataRef z737_ap_pfd_fd_cmd;              // laminar/B738/autopilot/pfd_fd_cmd
extern XPLMDataRef z737_ap_pfd_fd_cmd_fo;           // laminar/B738/autopilot/pfd_fd_cmd_fo
extern XPLMDataRef z737_ap_pfd_fd_cmd_fo_show;      // laminar/B738/autopilot/pfd_fd_cmd_fo_show
extern XPLMDataRef z737_ap_pfd_fd_cmd_show;         // laminar/B738/autopilot/pfd_fd_cmd_show
extern XPLMDataRef z737_ap_pfd_hdg_mode;            // laminar/B738/autopilot/pfd_hdg_mode
extern XPLMDataRef z737_ap_pfd_hdg_mode_arm;        // laminar/B738/autopilot/pfd_hdg_mode_arm
extern XPLMDataRef z737_ap_pfd_mode;                // laminar/B738/autopilot/pfd_mode
extern XPLMDataRef z737_ap_pfd_mode_fo;             // laminar/B738/autopilot/pfd_mode_fo
extern XPLMDataRef z737_ap_pfd_spd_mode;            // laminar/B738/autopilot/pfd_spd_mode
extern XPLMDataRef z737_ap_pfd_vorloc_lnav;         // laminar/B738/autopilot/pfd_vorloc_lnav
extern XPLMDataRef z737_ap_rec_alt_alert;           // laminar/B738/autopilot/rec_alt_alert
extern XPLMDataRef z737_ap_rec_alt_modes;           // laminar/B738/autopilot/rec_alt_modes
extern XPLMDataRef z737_ap_rec_app_alert;           // laminar/B738/autopilot/rec_app_alert
extern XPLMDataRef z737_ap_rec_cmd_modes;           // laminar/B738/autopilot/rec_cmd_modes
extern XPLMDataRef z737_ap_rec_cmd_modes_fo;        // laminar/B738/autopilot/rec_cmd_modes_fo
extern XPLMDataRef z737_ap_rec_cwr_p_mode;          // laminar/B738/autopilot/rec_cwr_p_mode
extern XPLMDataRef z737_ap_rec_cwr_r_mode;          // laminar/B738/autopilot/rec_cwr_r_mode
extern XPLMDataRef z737_ap_rec_hdg_modes;           // laminar/B738/autopilot/rec_hdg_modes
extern XPLMDataRef z737_ap_rec_sch_modes;           // laminar/B738/autopilot/rec_sch_modes
extern XPLMDataRef z737_ap_rec_thr2_modes;          // laminar/B738/autopilot/rec_thr2_modes
extern XPLMDataRef z737_ap_rec_thr_modes;           // laminar/B738/autopilot/rec_thr_modes
extern XPLMDataRef z737_ap_retard_status;           // laminar/B738/autopilot/retard_status
extern XPLMDataRef z737_ap_right_at_diseng_pos;     // laminar/B738/autopilot/right_at_diseng_pos
extern XPLMDataRef z737_ap_right_toga_pos;          // laminar/B738/autopilot/right_toga_pos
extern XPLMDataRef z737_ap_rollout_status;          // laminar/B738/autopilot/rollout_status
extern XPLMDataRef z737_ap_show_ias;                // laminar/B738/autopilot/show_ias
extern XPLMDataRef z737_ap_single_ch_status;        // laminar/B738/autopilot/single_ch_status
extern XPLMDataRef z737_ap_source_arm_pilot;        // laminar/B738/autopilot/source_arm_pilot
extern XPLMDataRef z737_ap_source_pilot;            // laminar/B738/autopilot/source_pilot
extern XPLMDataRef z737_ap_spd_interv_pos;          // laminar/B738/autopilot/spd_interv_pos
extern XPLMDataRef z737_ap_spd_interv_status;       // laminar/B738/autopilot/spd_interv_status
extern XPLMDataRef z737_ap_speed_mode;              // laminar/B738/autopilot/speed_mode
extern XPLMDataRef z737_ap_speed_pos;               // laminar/B738/autopilot/speed_pos
extern XPLMDataRef z737_ap_speed_status1;           // laminar/B738/autopilot/speed_status1
extern XPLMDataRef z737_ap_thr_hld_pfd;             // laminar/B738/autopilot/thr_hld_pfd
extern XPLMDataRef z737_ap_to_ga_pfd;               // laminar/B738/autopilot/to_ga_pfd
extern XPLMDataRef z737_ap_vnav_active;             // laminar/B738/autopilot/vnav_active
extern XPLMDataRef z737_ap_vnav_alt_mode;           // laminar/B738/autopilot/vnav_alt_mode
extern XPLMDataRef z737_ap_vnav_alt_pfd;            // laminar/B738/autopilot/vnav_alt_pfd
extern XPLMDataRef z737_ap_vnav_arm_pfd;            // laminar/B738/autopilot/vnav_arm_pfd
extern XPLMDataRef z737_ap_vnav_pos;                // laminar/B738/autopilot/vnav_pos
extern XPLMDataRef z737_ap_vnav_pth_pfd;            // laminar/B738/autopilot/vnav_pth_pfd
extern XPLMDataRef z737_ap_vnav_spd_pfd;            // laminar/B738/autopilot/vnav_spd_pfd
extern XPLMDataRef z737_ap_vnav_speed_trg;          // laminar/B738/autopilot/vnav_speed_trg
extern XPLMDataRef z737_ap_vnav_status1;            // laminar/B738/autopilot/vnav_status1
extern XPLMDataRef z737_ap_vnav_status2;            // laminar/B738/autopilot/vnav_status2
extern XPLMDataRef z737_ap_vorloc_pos;              // laminar/B738/autopilot/vorloc_pos
extern XPLMDataRef z737_ap_vorloc_status;           // laminar/B738/autopilot/vorloc_status
extern XPLMDataRef z737_ap_vs_pos;                  // laminar/B738/autopilot/vs_pos
extern XPLMDataRef z737_ap_vs_status;               // laminar/B738/autopilot/vs_status
extern XPLMDataRef z737_ap_vvi;                     // laminar/B738/autopilot/vvi
extern XPLMDataRef z737_ap_vvi_dial_show;           // laminar/B738/autopilot/vvi_dial_show
extern XPLMDataRef z737_ap_vvi_status_pfd;          // laminar/B738/autopilot/vvi_status_pfd

/*
 * EFIS
 */
extern XPLMDataRef z737_efis_EFIS_airport_on;             // laminar/B738/EFIS/EFIS_airport_on
extern XPLMDataRef z737_efis_EFIS_fix_on;                 // laminar/B738/EFIS/EFIS_fix_on
extern XPLMDataRef z737_efis_EFIS_fo_nav;                 // laminar/B738/EFIS/EFIS_fo_nav
extern XPLMDataRef z737_efis_EFIS_fo_wxr_terr;            // laminar/B738/EFIS/EFIS_fo_wxr_terr
extern XPLMDataRef z737_efis_EFIS_nav;                    // laminar/B738/EFIS/EFIS_nav
extern XPLMDataRef z737_efis_EFIS_vor_on;                 // laminar/B738/EFIS/EFIS_vor_on
extern XPLMDataRef z737_efis_EFIS_wx_on;                  // laminar/B738/EFIS/EFIS_wx_on
extern XPLMDataRef z737_efis_EFIS_wxr_terr;               // laminar/B738/EFIS/EFIS_wxr_terr
extern XPLMDataRef z737_efis_baro_box_copilot_show;       // laminar/B738/EFIS/baro_box_copilot_show
extern XPLMDataRef z737_efis_baro_box_pilot_show;         // laminar/B738/EFIS/baro_box_pilot_show
extern XPLMDataRef z737_efis_baro_sel_copilot_show;       // laminar/B738/EFIS/baro_sel_copilot_show
extern XPLMDataRef z737_efis_baro_sel_in_hg_copilot;      // laminar/B738/EFIS/baro_sel_in_hg_copilot
extern XPLMDataRef z737_efis_baro_sel_in_hg_pilot;        // laminar/B738/EFIS/baro_sel_in_hg_pilot
extern XPLMDataRef z737_efis_baro_sel_pilot_show;         // laminar/B738/EFIS/baro_sel_pilot_show
extern XPLMDataRef z737_efis_baro_set_std_copilot;        // laminar/B738/EFIS/baro_set_std_copilot
extern XPLMDataRef z737_efis_baro_set_std_pilot;          // laminar/B738/EFIS/baro_set_std_pilot
extern XPLMDataRef z737_efis_baro_std_box_copilot_show;   // laminar/B738/EFIS/baro_std_box_copilot_show
extern XPLMDataRef z737_efis_baro_std_box_pilot_show;     // laminar/B738/EFIS/baro_std_box_pilot_show
extern XPLMDataRef z737_efis_capt_data_status;            // laminar/B738/EFIS/capt/data_status
extern XPLMDataRef z737_efis_capt_map_range;              // laminar/B738/EFIS/capt/map_range
extern XPLMDataRef z737_efis_fo_EFIS_airport_on;          // laminar/B738/EFIS/fo/EFIS_airport_on
extern XPLMDataRef z737_efis_fo_EFIS_fix_on;              // laminar/B738/EFIS/fo/EFIS_fix_on
extern XPLMDataRef z737_efis_fo_EFIS_vor_on;              // laminar/B738/EFIS/fo/EFIS_vor_on
extern XPLMDataRef z737_efis_fo_EFIS_wx_on;               // laminar/B738/EFIS/fo/EFIS_wx_on
extern XPLMDataRef z737_efis_fo_data_status;              // laminar/B738/EFIS/fo/data_status
extern XPLMDataRef z737_efis_fo_map_range;                // laminar/B738/EFIS/fo/map_range
extern XPLMDataRef z737_efis_green_arc;                   // laminar/B738/EFIS/green_arc
extern XPLMDataRef z737_efis_green_arc_fo;                // laminar/B738/EFIS/green_arc_fo
extern XPLMDataRef z737_efis_green_arc_fo_show;           // laminar/B738/EFIS/green_arc_fo_show
extern XPLMDataRef z737_efis_green_arc_show;              // laminar/B738/EFIS/green_arc_show
extern XPLMDataRef z737_efis_ta_only_show;                // laminar/B738/EFIS/ta_only_show
extern XPLMDataRef z737_efis_ta_only_show_fo;             // laminar/B738/EFIS/ta_only_show_fo
extern XPLMDataRef z737_efis_tcas_ai_show;                // laminar/B738/EFIS/tcas_ai_show
extern XPLMDataRef z737_efis_tcas_ai_show_fo;             // laminar/B738/EFIS/tcas_ai_show_fo
extern XPLMDataRef z737_efis_tcas_fail_show;              // laminar/B738/EFIS/tcas_fail_show
extern XPLMDataRef z737_efis_tcas_fail_show_fo;           // laminar/B738/EFIS/tcas_fail_show_fo
extern XPLMDataRef z737_efis_tcas_off_show;               // laminar/B738/EFIS/tcas_off_show
extern XPLMDataRef z737_efis_tcas_off_show_fo;            // laminar/B738/EFIS/tcas_off_show_fo
extern XPLMDataRef z737_efis_tcas_on;                     // laminar/B738/EFIS/tcas_on
extern XPLMDataRef z737_efis_tcas_on_fo;                  // laminar/B738/EFIS/tcas_on_fo
extern XPLMDataRef z737_efis_tcas_show;                   // laminar/B738/EFIS/tcas_show
extern XPLMDataRef z737_efis_tcas_show_fo;                // laminar/B738/EFIS/tcas_show_fo
extern XPLMDataRef z737_efis_tcas_test_show;              // laminar/B738/EFIS/tcas_test_show
extern XPLMDataRef z737_efis_tcas_test_show_fo;           // laminar/B738/EFIS/tcas_test_show_fo
extern XPLMDataRef z737_efis_tfc_show;                    // laminar/B738/EFIS/tfc_show
extern XPLMDataRef z737_efis_tfc_show_fo;                 // laminar/B738/EFIS/tfc_show_fo
extern XPLMDataRef z737_efis_ctrl_capt_baro_in_hpa;       // laminar/B738/EFIS_control/capt/baro_in_hpa
extern XPLMDataRef z737_efis_ctrl_capt_baro_in_hpa_pfd;   // laminar/B738/EFIS_control/capt/baro_in_hpa_pfd
extern XPLMDataRef z737_efis_ctrl_capt_baro_knob;         // laminar/B738/EFIS_control/capt/baro_knob
extern XPLMDataRef z737_efis_ctrl_capt_exp_map;           // laminar/B738/EFIS_control/capt/exp_map
extern XPLMDataRef z737_efis_ctrl_capt_map_mode_pos;      // laminar/B738/EFIS_control/capt/map_mode_pos
extern XPLMDataRef z737_efis_ctrl_capt_minimums_dh;       // laminar/B738/EFIS_control/capt/minimums_dh
extern XPLMDataRef z737_efis_ctrl_capt_minimums_dh_pfd;   // laminar/B738/EFIS_control/capt/minimums_dh_pfd
extern XPLMDataRef z737_efis_ctrl_capt_push_button_arpt;  // laminar/B738/EFIS_control/capt/push_button/arpt
extern XPLMDataRef z737_efis_ctrl_capt_push_button_ctr;   // laminar/B738/EFIS_control/capt/push_button/ctr
extern XPLMDataRef z737_efis_ctrl_capt_push_button_data;  // laminar/B738/EFIS_control/capt/push_button/data
extern XPLMDataRef z737_efis_ctrl_capt_push_button_fpv;   // laminar/B738/EFIS_control/capt/push_button/fpv
extern XPLMDataRef z737_efis_ctrl_capt_push_button_mtrs;  // laminar/B738/EFIS_control/capt/push_button/mtrs
extern XPLMDataRef z737_efis_ctrl_capt_push_button_pos;   // laminar/B738/EFIS_control/capt/push_button/pos
extern XPLMDataRef z737_efis_ctrl_capt_push_button_rst;   // laminar/B738/EFIS_control/capt/push_button/rst
extern XPLMDataRef z737_efis_ctrl_capt_push_button_sta;   // laminar/B738/EFIS_control/capt/push_button/sta
extern XPLMDataRef z737_efis_ctrl_capt_push_button_std;   // laminar/B738/EFIS_control/capt/push_button/std
extern XPLMDataRef z737_efis_ctrl_capt_push_button_terr;  // laminar/B738/EFIS_control/capt/push_button/terr
extern XPLMDataRef z737_efis_ctrl_capt_push_button_tfc;   // laminar/B738/EFIS_control/capt/push_button/tfc
extern XPLMDataRef z737_efis_ctrl_capt_push_button_wpt;   // laminar/B738/EFIS_control/capt/push_button/wpt
extern XPLMDataRef z737_efis_ctrl_capt_push_button_wxr;   // laminar/B738/EFIS_control/capt/push_button/wxr
extern XPLMDataRef z737_efis_ctrl_capt_rings;             // laminar/B738/EFIS_control/capt/rings
extern XPLMDataRef z737_efis_ctrl_capt_terr_on;           // laminar/B738/EFIS_control/capt/terr_on
extern XPLMDataRef z737_efis_ctrl_capt_vor1_off_pfd;      // laminar/B738/EFIS_control/capt/vor1_off_pfd
extern XPLMDataRef z737_efis_ctrl_capt_vor1_off_pos;      // laminar/B738/EFIS_control/capt/vor1_off_pos
extern XPLMDataRef z737_efis_ctrl_capt_vor2_off_pfd;      // laminar/B738/EFIS_control/capt/vor2_off_pfd
extern XPLMDataRef z737_efis_ctrl_capt_vor2_off_pos;      // laminar/B738/EFIS_control/capt/vor2_off_pos
extern XPLMDataRef z737_efis_ctrl_capt_vsd_map;           // laminar/B738/EFIS_control/capt/vsd_map
extern XPLMDataRef z737_efis_ctrl_capt_minimums;          // laminar/B738/EFIS_control/cpt/minimums
extern XPLMDataRef z737_efis_ctrl_capt_minimums_pfd;      // laminar/B738/EFIS_control/cpt/minimums_pfd
extern XPLMDataRef z737_efis_ctrl_capt_minimums_show;     // laminar/B738/EFIS_control/cpt/minimums_show
extern XPLMDataRef z737_efis_ctrl_fo_baro_in_hpa;         // laminar/B738/EFIS_control/fo/baro_in_hpa
extern XPLMDataRef z737_efis_ctrl_fo_baro_in_hpa_fo;      // laminar/B738/EFIS_control/fo/baro_in_hpa_fo
extern XPLMDataRef z737_efis_ctrl_fo_baro_knob;           // laminar/B738/EFIS_control/fo/baro_knob
extern XPLMDataRef z737_efis_ctrl_fo_exp_map;             // laminar/B738/EFIS_control/fo/exp_map
extern XPLMDataRef z737_efis_ctrl_fo_map_mode_pos;        // laminar/B738/EFIS_control/fo/map_mode_pos
extern XPLMDataRef z737_efis_ctrl_fo_minimums;            // laminar/B738/EFIS_control/fo/minimums
extern XPLMDataRef z737_efis_ctrl_fo_minimums_dh;         // laminar/B738/EFIS_control/fo/minimums_dh
extern XPLMDataRef z737_efis_ctrl_fo_minimums_dh_pfd;     // laminar/B738/EFIS_control/fo/minimums_dh_pfd
extern XPLMDataRef z737_efis_ctrl_fo_minimums_pfd;        // laminar/B738/EFIS_control/fo/minimums_pfd
extern XPLMDataRef z737_efis_ctrl_fo_minimums_show;       // laminar/B738/EFIS_control/fo/minimums_show
extern XPLMDataRef z737_efis_ctrl_fo_push_button_arpt;    // laminar/B738/EFIS_control/fo/push_button/arpt
extern XPLMDataRef z737_efis_ctrl_fo_push_button_ctr;     // laminar/B738/EFIS_control/fo/push_button/ctr
extern XPLMDataRef z737_efis_ctrl_fo_push_button_data;    // laminar/B738/EFIS_control/fo/push_button/data
extern XPLMDataRef z737_efis_ctrl_fo_push_button_fpv;     // laminar/B738/EFIS_control/fo/push_button/fpv
extern XPLMDataRef z737_efis_ctrl_fo_push_button_mtrs;    // laminar/B738/EFIS_control/fo/push_button/mtrs
extern XPLMDataRef z737_efis_ctrl_fo_push_button_pos;     // laminar/B738/EFIS_control/fo/push_button/pos
extern XPLMDataRef z737_efis_ctrl_fo_push_button_rst;     // laminar/B738/EFIS_control/fo/push_button/rst
extern XPLMDataRef z737_efis_ctrl_fo_push_button_sta;     // laminar/B738/EFIS_control/fo/push_button/sta
extern XPLMDataRef z737_efis_ctrl_fo_push_button_std;     // laminar/B738/EFIS_control/fo/push_button/std
extern XPLMDataRef z737_efis_ctrl_fo_push_button_terr;    // laminar/B738/EFIS_control/fo/push_button/terr
extern XPLMDataRef z737_efis_ctrl_fo_push_button_tfc;     // laminar/B738/EFIS_control/fo/push_button/tfc
extern XPLMDataRef z737_efis_ctrl_fo_push_button_wpt;     // laminar/B738/EFIS_control/fo/push_button/wpt
extern XPLMDataRef z737_efis_ctrl_fo_push_button_wxr;     // laminar/B738/EFIS_control/fo/push_button/wxr
extern XPLMDataRef z737_efis_ctrl_fo_rings;               // laminar/B738/EFIS_control/fo/rings
extern XPLMDataRef z737_efis_ctrl_fo_terr_on;             // laminar/B738/EFIS_control/fo/terr_on
extern XPLMDataRef z737_efis_ctrl_fo_vor1_off_pfd;        // laminar/B738/EFIS_control/fo/vor1_off_pfd
extern XPLMDataRef z737_efis_ctrl_fo_vor1_off_pos;        // laminar/B738/EFIS_control/fo/vor1_off_pos
extern XPLMDataRef z737_efis_ctrl_fo_vor2_off_pfd;        // laminar/B738/EFIS_control/fo/vor2_off_pfd
extern XPLMDataRef z737_efis_ctrl_fo_vor2_off_pos;        // laminar/B738/EFIS_control/fo/vor2_off_pos
extern XPLMDataRef z737_efis_ctrl_fo_vsd_map;             // laminar/B738/EFIS_control/fo/vsd_map
extern XPLMDataRef z737_efis_ctrl_pfd_baro_min_cpt;       // laminar/B738/EFIS_control/pfd/baro_min_cpt
extern XPLMDataRef z737_efis_ctrl_pfd_baro_min_cpt_show;  // laminar/B738/EFIS_control/pfd/baro_min_cpt_show
extern XPLMDataRef z737_efis_ctrl_pfd_baro_min_fo;        // laminar/B738/EFIS_control/pfd/baro_min_fo
extern XPLMDataRef z737_efis_ctrl_pfd_baro_min_fo_show;   // laminar/B738/EFIS_control/pfd/baro_min_fo_show

/*
 * Standby instruments
 */
extern XPLMDataRef z737_gauges_altimeter_baro ;           // laminar/B738/gauges/standby_altimeter_baro
extern XPLMDataRef z737_gauges_altitude_ft;               // laminar/B738/gauges/standby_altitude_ft
extern XPLMDataRef z737_gauges_alt_mode;                  // laminar/B738/gauges/standby_alt_mode
extern XPLMDataRef z737_gauges_alt_std_mode;              // laminar/B738/gauges/standby_alt_std_mode
extern XPLMDataRef z737_gauges_mode;                      // laminar/B738/gauges/standby_mode

/*
 * Doors
 * indicators [float 0=Closed, 1=Open, between 0 and 1=moving]
 */
extern XPLMDataRef z737_doors_aft_cargo;       // 737u/doors/aft_Cargo
extern XPLMDataRef z737_doors_fwd_cargo;       // 737u/doors/Fwd_Cargo
extern XPLMDataRef z737_doors_fwd_left;        // 737u/doors/L1
extern XPLMDataRef z737_doors_aft_left;        // 737u/doors/L2
extern XPLMDataRef z737_doors_fwd_right;       // 737u/doors/R1
extern XPLMDataRef z737_doors_aft_right;       // 737u/doors/R2
extern XPLMDataRef z737_doors_emerg_right_aft; // 737u/doors/emerg1
extern XPLMDataRef z737_doors_emerg_right_fwd; // 737u/doors/emerg2
extern XPLMDataRef z737_doors_emerg_left_aft;  // 737u/doors/emerg3
extern XPLMDataRef z737_doors_emerg_left_fwd;  // 737u/doors/emerg4
extern XPLMDataRef z737_doors_air_stairs;      // laminar/B738/annunciator/airstair
extern XPLMDataRef z737_doors_equip;           // laminar/B738/annunciator/equip_door

extern int z737_ready;
extern int z737_version;
extern int z737_cdu_ready;
extern int z737_msg_count;
extern int z737_fmc_keypressed;


/*
 *  Key codes (values passed with Z737_KEY_PRESS ID)
 */

// FMC1 KEYS
#define Z737_KEY_FMC1_LSK1L      0
#define Z737_KEY_FMC1_LSK2L      1
#define Z737_KEY_FMC1_LSK3L      2
#define Z737_KEY_FMC1_LSK4L      3
#define Z737_KEY_FMC1_LSK5L      4
#define Z737_KEY_FMC1_LSK6L      5
#define Z737_KEY_FMC1_LSK1R      6
#define Z737_KEY_FMC1_LSK2R      7
#define Z737_KEY_FMC1_LSK3R      8
#define Z737_KEY_FMC1_LSK4R      9
#define Z737_KEY_FMC1_LSK5R      10
#define Z737_KEY_FMC1_LSK6R      11

#define Z737_KEY_FMC1_INIT       12
#define Z737_KEY_FMC1_RTE        13
#define Z737_KEY_FMC1_DEP_ARR    14
#define Z737_KEY_FMC1_AP         15
#define Z737_KEY_FMC1_VNAV       16

#define Z737_KEY_FMC1_FIX        17
#define Z737_KEY_FMC1_LEGS       18
#define Z737_KEY_FMC1_HOLD       19
#define Z737_KEY_FMC1_PERF       20
#define Z737_KEY_FMC1_PROG       21
#define Z737_KEY_FMC1_EXEC       22
#define Z737_KEY_FMC1_MENU       23

#define Z737_KEY_FMC1_PREV_PAGE  25
#define Z737_KEY_FMC1_NEXT_PAGE  26

#define Z737_KEY_FMC1_A          27
#define Z737_KEY_FMC1_B          28
#define Z737_KEY_FMC1_C          29
#define Z737_KEY_FMC1_D          30
#define Z737_KEY_FMC1_E          31
#define Z737_KEY_FMC1_F          32
#define Z737_KEY_FMC1_G          33
#define Z737_KEY_FMC1_H          34
#define Z737_KEY_FMC1_I          35
#define Z737_KEY_FMC1_J          36
#define Z737_KEY_FMC1_K          37
#define Z737_KEY_FMC1_L          38
#define Z737_KEY_FMC1_M          39
#define Z737_KEY_FMC1_N          40
#define Z737_KEY_FMC1_O          41
#define Z737_KEY_FMC1_P          42
#define Z737_KEY_FMC1_Q          43
#define Z737_KEY_FMC1_R          44
#define Z737_KEY_FMC1_S          45
#define Z737_KEY_FMC1_T          46
#define Z737_KEY_FMC1_U          47
#define Z737_KEY_FMC1_V          48
#define Z737_KEY_FMC1_W          49
#define Z737_KEY_FMC1_X          50
#define Z737_KEY_FMC1_Y          51
#define Z737_KEY_FMC1_Z          52

#define Z737_KEY_FMC1_DEL        54
#define Z737_KEY_FMC1_SLASH      55

#define Z737_KEY_FMC1_0          56
#define Z737_KEY_FMC1_1          57
#define Z737_KEY_FMC1_2          58
#define Z737_KEY_FMC1_3          59
#define Z737_KEY_FMC1_4          60
#define Z737_KEY_FMC1_5          61
#define Z737_KEY_FMC1_6          62
#define Z737_KEY_FMC1_7          63
#define Z737_KEY_FMC1_8          64
#define Z737_KEY_FMC1_9          65
#define Z737_KEY_FMC1_DOT        66
#define Z737_KEY_FMC1_CLR        67
#define Z737_KEY_FMC1_PLUS_M     68
#define Z737_KEY_FMC1_SPACE      69

#define Z737_KEY_FMC1_CLB        70
#define Z737_KEY_FMC1_CRZ        71
#define Z737_KEY_FMC1_DES        72
#define Z737_KEY_FMC1_FMC_COMM   73
#define Z737_KEY_FMC1_ATC        74
#define Z737_KEY_FMC1_BRT        75


// FMC2 KEYS

// FMC1 KEYS
#define Z737_KEY_FMC2_LSK1L      80
#define Z737_KEY_FMC2_LSK2L      81
#define Z737_KEY_FMC2_LSK3L      82
#define Z737_KEY_FMC2_LSK4L      83
#define Z737_KEY_FMC2_LSK5L      84
#define Z737_KEY_FMC2_LSK6L      85
#define Z737_KEY_FMC2_LSK1R      86
#define Z737_KEY_FMC2_LSK2R      87
#define Z737_KEY_FMC2_LSK3R      88
#define Z737_KEY_FMC2_LSK4R      89
#define Z737_KEY_FMC2_LSK5R      90
#define Z737_KEY_FMC2_LSK6R      91

#define Z737_KEY_FMC2_INIT       92
#define Z737_KEY_FMC2_RTE        93
#define Z737_KEY_FMC2_DEP_ARR    94
#define Z737_KEY_FMC2_AP         95
#define Z737_KEY_FMC2_VNAV       96

#define Z737_KEY_FMC2_FIX        97
#define Z737_KEY_FMC2_LEGS       98
#define Z737_KEY_FMC2_HOLD       99
#define Z737_KEY_FMC2_PERF       100
#define Z737_KEY_FMC2_PROG       101
#define Z737_KEY_FMC2_EXEC       102
#define Z737_KEY_FMC2_MENU       103

#define Z737_KEY_FMC2_PREV_PAGE  105
#define Z737_KEY_FMC2_NEXT_PAGE  106

#define Z737_KEY_FMC2_A          107
#define Z737_KEY_FMC2_B          108
#define Z737_KEY_FMC2_C          109
#define Z737_KEY_FMC2_D          110
#define Z737_KEY_FMC2_E          111
#define Z737_KEY_FMC2_F          112
#define Z737_KEY_FMC2_G          113
#define Z737_KEY_FMC2_H          114
#define Z737_KEY_FMC2_I          115
#define Z737_KEY_FMC2_J          116
#define Z737_KEY_FMC2_K          117
#define Z737_KEY_FMC2_L          118
#define Z737_KEY_FMC2_M          119
#define Z737_KEY_FMC2_N          120
#define Z737_KEY_FMC2_O          121
#define Z737_KEY_FMC2_P          122
#define Z737_KEY_FMC2_Q          123
#define Z737_KEY_FMC2_R          124
#define Z737_KEY_FMC2_S          125
#define Z737_KEY_FMC2_T          126
#define Z737_KEY_FMC2_U          127
#define Z737_KEY_FMC2_V          128
#define Z737_KEY_FMC2_W          129
#define Z737_KEY_FMC2_X          130
#define Z737_KEY_FMC2_Y          131
#define Z737_KEY_FMC2_Z          132

#define Z737_KEY_FMC2_DEL        134
#define Z737_KEY_FMC2_SLASH      135

#define Z737_KEY_FMC2_0          136
#define Z737_KEY_FMC2_1          137
#define Z737_KEY_FMC2_2          138
#define Z737_KEY_FMC2_3          139
#define Z737_KEY_FMC2_4          140
#define Z737_KEY_FMC2_5          141
#define Z737_KEY_FMC2_6          142
#define Z737_KEY_FMC2_7          143
#define Z737_KEY_FMC2_8          144
#define Z737_KEY_FMC2_9          145
#define Z737_KEY_FMC2_DOT        146
#define Z737_KEY_FMC2_CLR        147
#define Z737_KEY_FMC2_PLUS_M     148
#define Z737_KEY_FMC2_SPACE      149

#define Z737_KEY_FMC2_CLB        150
#define Z737_KEY_FMC2_CRZ        151
#define Z737_KEY_FMC2_DES        152
#define Z737_KEY_FMC2_FMC_COMM   153
#define Z737_KEY_FMC2_ATC        154
#define Z737_KEY_FMC2_BRT        155

// END
#define Z737_KEY_MAX              160

// CDU Keys
extern XPLMCommandRef z737_command[Z737_KEY_MAX];

// global functions
void findZibo737DataRefs(void);
float checkZibo737Callback(float, float, int, void *);
void writeZibo737DataRef(int, float);

#endif /* DATAREFS_Z_737_H_ */
