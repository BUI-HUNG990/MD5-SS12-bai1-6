package ra.edu.ss12b1.dto;

import org.springframework.web.multipart.MultipartFile;

public class PostDTO {
    private String content;
    private MultipartFile image;

    // Getter & Setter
    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }
    public MultipartFile getImage() {
        return image;
    }
    public void setImage(MultipartFile image) {
        this.image = image;
    }
}
