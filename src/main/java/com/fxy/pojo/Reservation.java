package com.fxy.pojo;


public class Reservation {

  private long id;
  private String reservationNo;
  private long userId;
  private long venueId;
  private long courtId;
  private java.sql.Date reserveDate;
  private double totalAmount;
  private long status;
  private java.sql.Timestamp cancelTime;
  private java.sql.Timestamp finishTime;
  private String remark;
  private long isDeleted;
  private java.sql.Timestamp createTime;
  private java.sql.Timestamp updateTime;


  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }


  public String getReservationNo() {
    return reservationNo;
  }

  public void setReservationNo(String reservationNo) {
    this.reservationNo = reservationNo;
  }


  public long getUserId() {
    return userId;
  }

  public void setUserId(long userId) {
    this.userId = userId;
  }


  public long getVenueId() {
    return venueId;
  }

  public void setVenueId(long venueId) {
    this.venueId = venueId;
  }


  public long getCourtId() {
    return courtId;
  }

  public void setCourtId(long courtId) {
    this.courtId = courtId;
  }


  public java.sql.Date getReserveDate() {
    return reserveDate;
  }

  public void setReserveDate(java.sql.Date reserveDate) {
    this.reserveDate = reserveDate;
  }


  public double getTotalAmount() {
    return totalAmount;
  }

  public void setTotalAmount(double totalAmount) {
    this.totalAmount = totalAmount;
  }


  public long getStatus() {
    return status;
  }

  public void setStatus(long status) {
    this.status = status;
  }


  public java.sql.Timestamp getCancelTime() {
    return cancelTime;
  }

  public void setCancelTime(java.sql.Timestamp cancelTime) {
    this.cancelTime = cancelTime;
  }


  public java.sql.Timestamp getFinishTime() {
    return finishTime;
  }

  public void setFinishTime(java.sql.Timestamp finishTime) {
    this.finishTime = finishTime;
  }


  public String getRemark() {
    return remark;
  }

  public void setRemark(String remark) {
    this.remark = remark;
  }


  public long getIsDeleted() {
    return isDeleted;
  }

  public void setIsDeleted(long isDeleted) {
    this.isDeleted = isDeleted;
  }


  public java.sql.Timestamp getCreateTime() {
    return createTime;
  }

  public void setCreateTime(java.sql.Timestamp createTime) {
    this.createTime = createTime;
  }


  public java.sql.Timestamp getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(java.sql.Timestamp updateTime) {
    this.updateTime = updateTime;
  }

}
