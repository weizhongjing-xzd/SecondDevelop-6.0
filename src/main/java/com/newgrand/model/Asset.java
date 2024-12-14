package com.newgrand.model;

public class Asset {
    private long phid;
    private String bill_no;
    private String u_ly;
    private String u_sbmc;
    private String u_lx;
    private String u_gg;
    private String u_cj;
    private String u_ccrq;
    private Double u_yz;
    private String u_zt;
    private String u_zk;
    private String pc;
    private String u_jcrq;
    private String u_cq;

    public Asset() {
    }

    public Asset(long phid, String bill_no, String u_ly, String u_sbmc, String u_lx, String u_gg, String u_cj, String u_ccrq, Double u_yz, String u_zt, String u_zk, String pc, String u_jcrq, String u_cq) {
        this.phid = phid;
        this.bill_no = bill_no;
        this.u_ly = u_ly;
        this.u_sbmc = u_sbmc;
        this.u_lx = u_lx;
        this.u_gg = u_gg;
        this.u_cj = u_cj;
        this.u_ccrq = u_ccrq;
        this.u_yz = u_yz;
        this.u_zt = u_zt;
        this.u_zk = u_zk;
        this.pc = pc;
        this.u_jcrq = u_jcrq;
        this.u_cq = u_cq;
    }

    public long getPhid() {
        return phid;
    }

    public void setPhid(long phid) {
        this.phid = phid;
    }

    public String getBill_no() {
        return bill_no;
    }

    public void setBill_no(String bill_no) {
        this.bill_no = bill_no;
    }

    public String getU_ly() {
        return u_ly;
    }

    public void setU_ly(String u_ly) {
        this.u_ly = u_ly;
    }

    public String getU_sbmc() {
        return u_sbmc;
    }

    public void setU_sbmc(String u_sbmc) {
        this.u_sbmc = u_sbmc;
    }

    public String getU_lx() {
        return u_lx;
    }

    public void setU_lx(String u_lx) {
        this.u_lx = u_lx;
    }

    public String getU_gg() {
        return u_gg;
    }

    public void setU_gg(String u_gg) {
        this.u_gg = u_gg;
    }

    public String getU_cj() {
        return u_cj;
    }

    public void setU_cj(String u_cj) {
        this.u_cj = u_cj;
    }

    public String getU_ccrq() {
        return u_ccrq;
    }

    public void setU_ccrq(String u_ccrq) {
        this.u_ccrq = u_ccrq;
    }

    public Double getU_yz() {
        return u_yz;
    }

    public void setU_yz(Double u_yz) {
        this.u_yz = u_yz;
    }

    public String getU_zt() {
        return u_zt;
    }

    public void setU_zt(String u_zt) {
        this.u_zt = u_zt;
    }

    public String getU_zk() {
        return u_zk;
    }

    public void setU_zk(String u_zk) {
        this.u_zk = u_zk;
    }

    public String getPc() {
        return pc;
    }

    public void setPc(String pc) {
        this.pc = pc;
    }

    public String getU_jcrq() {
        return u_jcrq;
    }

    public void setU_jcrq(String u_jcrq) {
        this.u_jcrq = u_jcrq;
    }

    public String getU_cq() {
        return u_cq;
    }

    public void setU_cq(String u_cq) {
        this.u_cq = u_cq;
    }

    @Override
    public String toString() {
        return "Assets{" +
                "phid=" + phid +
                ", bill_no='" + bill_no + '\'' +
                ", u_ly='" + u_ly + '\'' +
                ", u_sbmc='" + u_sbmc + '\'' +
                ", u_lx='" + u_lx + '\'' +
                ", u_gg='" + u_gg + '\'' +
                ", u_cj='" + u_cj + '\'' +
                ", u_ccrq='" + u_ccrq + '\'' +
                ", u_yz=" + u_yz +
                ", u_zt='" + u_zt + '\'' +
                ", u_zk='" + u_zk + '\'' +
                ", pc='" + pc + '\'' +
                ", u_jcrq='" + u_jcrq + '\'' +
                ", u_cq='" + u_cq + '\'' +
                '}';
    }
}
