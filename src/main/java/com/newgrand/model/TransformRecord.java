package com.newgrand.model;

public class TransformRecord {
    private long phid;
    private String bill_no;
    private String dbrq;
    private String remarks;

    public TransformRecord() {
    }

    public TransformRecord(long phid, String bill_no, String dbrq, String remarks) {
        this.phid = phid;
        this.bill_no = bill_no;
        this.dbrq = dbrq;
        this.remarks = remarks;
    }

    @Override
    public String toString() {
        return "TransformRecord{" +
                "phid=" + phid +
                ", bill_no='" + bill_no + '\'' +
                ", dbrq='" + dbrq + '\'' +
                ", remarks='" + remarks + '\'' +
                '}';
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

    public String getDbrq() {
        return dbrq;
    }

    public void setDbrq(String dbrq) {
        this.dbrq = dbrq;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}