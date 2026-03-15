package vn.ptithcm.e22.myauction.dto;

public class AuctionParticipantDTO {
    private String time;
    private String userName;
    private Double price;

    public AuctionParticipantDTO() {}

    public AuctionParticipantDTO(String time, String userName, Double price) {
        this.time = time;
        this.userName = userName;
        this.price = price;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}


