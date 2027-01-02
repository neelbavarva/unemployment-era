package creational.builder;

public class Builder {
    public void main(String[] args) {
        User user = new User.Builder().firstName("Neel").lastName("Bavarva").build();
    }
}
