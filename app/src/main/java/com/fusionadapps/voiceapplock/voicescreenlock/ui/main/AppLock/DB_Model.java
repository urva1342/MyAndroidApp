package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock;

public class DB_Model {
    String checkk;
    int id;
    String p_name;
    String pos;

    public Integer getId() {
        return Integer.valueOf(this.id);
    }

    public void setId(Integer num) {
        this.id = this.id;
    }

    public String getPos() {
        return this.pos;
    }

    public void setPos(String str) {
        this.pos = str;
    }

    public String getP_name() {
        return this.p_name;
    }

    public void setP_name(String str) {
        this.p_name = str;
    }

    public String getCheck() {
        return this.checkk;
    }

    public void setCheck(String str) {
        this.checkk = str;
    }
}
