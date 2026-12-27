package domain;

import dataaccess.SubscriptionDAO;
import dataaccess.MemberDAO;
import java.time.LocalDate;

public class SubscriptionController {

	private SubscriptionDAO subscriptionDAO;

	private MemberDAO memberDAO;

	public Subscription createSubscription(String familyID, String memberID, String planType, LocalDate startDate) {
		return null;
	}

}
