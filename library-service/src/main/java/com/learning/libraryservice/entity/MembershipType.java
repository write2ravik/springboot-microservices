package com.learning.libraryservice.entity;

public enum MembershipType {
  STANDARD(3),
  PREMIUM(5);

  private final int maxActiveLoans;

  MembershipType(int maxActiveLoans) {
    this.maxActiveLoans = maxActiveLoans;
  }

  public int getMaxActiveLoans() {
    return maxActiveLoans;
  }
}
