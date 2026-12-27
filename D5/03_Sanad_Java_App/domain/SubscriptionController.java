package domain;

import java.time.LocalDate;
import dataaccess.MemberDAO;
import dataaccess.SubscriptionDAO;

public class SubscriptionController {
    private MemberDAO memberDAO;
    private SubscriptionDAO subscriptionDAO;

    public Subscription createSubscription(String familyID, String memberID, String planType, LocalDate startDate) {
        return null;
    }
}
