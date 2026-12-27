package domain;

import java.time.LocalDateTime;

public class VisitRating {
    private String ratingID;
    private int score;
    private String comment;
    private LocalDateTime ratedAt;

    public int getScore() {
        return score;
    }
}
