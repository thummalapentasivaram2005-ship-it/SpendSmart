
package com.spendsmart.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private double amount;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;
    @Transient
private Double spent;

@Transient
private Double remaining;
@Transient
private String recommendation;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Budget() {
    }

    public Long getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

  public Integer getMonth() {
    return month;
}

public void setMonth(Integer month) {
    this.month = month;
}

public Integer getYear() {
    return year;
}

public void setYear(Integer year) {
    this.year = year;
}

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
    public Double getSpent() {
    return spent;
}

public void setSpent(Double spent) {
    this.spent = spent;
}

public Double getRemaining() {
    return remaining;
}

public void setRemaining(Double remaining) {
    this.remaining = remaining;
}
public String getStatus() {
    if (remaining != null && remaining < 0) {
        return "Budget Exceeded";
    }
    return "Within Budget";
}
public Double getSpentPercentage() {
    if (amount <= 0) {
        return 0.0;
    }

    return (spent / amount) * 100;
}
public String getRecommendation() {
    return recommendation;
}

public void setRecommendation(String recommendation) {
    this.recommendation = recommendation;
}
}
