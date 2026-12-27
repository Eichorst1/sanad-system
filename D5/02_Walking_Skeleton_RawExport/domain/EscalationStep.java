package domain;

import java.time.LocalDateTime;

public class EscalationStep {

	private int stepNo;

	private int stepLevel;

	private String action;

	private String result;

	private String note;

	private LocalDateTime stepTime;

	public void setResult(String result) {

	}

	public FamilyContact getContactAfter(int callOrder) {
		return null;
	}

}
