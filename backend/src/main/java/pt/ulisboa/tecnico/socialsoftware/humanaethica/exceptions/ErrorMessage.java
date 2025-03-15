package pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions;

public enum ErrorMessage {
    INVALID_TYPE_FOR_AUTH_USER("Invalid type for auth user"),
    INVALID_AUTH_USERNAME("Username: %s, belongs to a different authentication method"),
    INVALID_INSTITUTION_NAME("Name: %s, is not valid"),
    USERNAME_ALREADY_EXIST("Username: %s, already exist"),
    NIF_ALREADY_EXIST("Institution with NIF: %s, already exist"),
    INVALID_EMAIL("The mail %s is invalid."),
    INVALID_NIF("The NIF %s is invalid."),
    INVALID_PASSWORD("The password %s is invalid."),
    INVALID_ROLE("The Role %s is invalid."),
    INVALID_STATE("The State %s is invalid"),
    AUTHUSER_NOT_FOUND("AuthUser not found with id %d"),
    USER_NOT_FOUND("User not found with username %s"),
    INSTITUTION_NOT_FOUND("Institution not found with id %d"),
    USER_NOT_APPROVED("The member of this institution is not yet approved"),
    USER_ALREADY_ACTIVE("User is already active with username %s"),
    INVALID_CONFIRMATION_TOKEN("Invalid confirmation token"),
    EXPIRED_CONFIRMATION_TOKEN("Expired confirmation token"),
    INVALID_LOGIN_CREDENTIALS("Invalid login credentials"),
    DUPLICATE_USER("Duplicate user: %s"),
    INVALID_THEME_NAME("Name: %s, is not valid"),
    THEME_NOT_FOUND("Theme not found with id %d"),
    ACCESS_DENIED("You do not have permission to view this resource"),
    THEME_ALREADY_EXISTS("This theme already exists"),
    THEME_CAN_NOT_BE_DELETED("Theme %s can not be deleted because has associated Institutions"),
    THEME_NOT_APPROVED("Theme %s is not yet approved"),

    // Activity
    ACTIVITY_NOT_FOUND("Activity not found with id %d"),
    ACTIVITY_NAME_INVALID("Activity Name: %s, is not valid"),
    ACTIVITY_REGION_NAME_INVALID("Region Name: %s, is not valid"),
    ACTIVITY_SHOULD_HAVE_ONE_TO_FIVE_PARTICIPANTS("Activity should have one to five participants"),
    ACTIVITY_DESCRIPTION_INVALID("Activity description is missing"),
    ACTIVITY_INVALID_DATE("Date format for %s is invalid"),
    ACTIVITY_APPLICATION_DEADLINE_AFTER_START("Activity Enrollment deadline is after start"),
    ACTIVITY_START_AFTER_END("Activity start is after end"),
    ACTIVITY_ALREADY_APPROVED("Activity is already approved with name %s"),
    ACTIVITY_ALREADY_EXISTS("Activity already exists in database"),
    ACTIVITY_ALREADY_SUSPENDED("Activity is already suspended with name %s"),
    ACTIVITY_SUSPENSION_JUSTIFICATION_INVALID("Activity suspension justification is invalid."),
    ACTIVITY_SUSPENSION_AFTER_END("Activity can't be suspended after ended."),
    ACTIVITY_ALREADY_REPORTED("Activity is already reported with name %s"),
    ACTIVITY_ALREADY_SUGGESTED_BY_USER("Activity name already used."),
    INVALID_ACTIVITY_LENGTH("Description too short."),
    ENROLLMENT_NOT_FOUND("Enrollment not found with id %d"),
    ENROLLMENT_REQUIRES_MOTIVATION("To apply to an activity you have to write a motivation longer than 10 characters"),
    ENROLLMENT_VOLUNTEER_IS_ALREADY_ENROLLED("The volunteer is already enrolled"),
    ENROLLMENT_AFTER_DEADLINE("The enrollment period is already closed"),
    PARTICIPATION_IS_FULL("No vacancies"),
    PARTICIPATION_ACCEPTANCE_BEFORE_DEADLINE("The enrollment period is still open"),
    PARTICIPATION_NOT_FOUND("Participation not found with id %d"),
    PARTICIPATION_RATING_BEFORE_END("Rate only after activity end"),
    PARTICIPATION_RATING_BETWEEN_ONE_AND_FIVE("Rating %d is not in the range 1 to 5"),
    PARTICIPATION_REVIEW_LENGTH_INVALID("Invalid review with length %d"),
    PARTICIPATION_VOLUNTEER_IS_ALREADY_PARTICIPATING("The volunteer is already participating"),
    PARTICIPATION_REQUIRES_INFORMATION("Information about participation is required"),
    PARTICIPATION_MEMBER_REVIEW_NOT_ALLOWED("Members cannot create or edit a volunteer review"),
    PARTICIPATION_VOLUNTEER_REVIEW_NOT_ALLOWED("Volunteers cannot create or edit a member review"),
    PARTICIPATION_INVALID_RATING("Participation cannot be created with both volunteer and member ratings"),
    ASSESSMENT_VOLUNTEER_CAN_ASSESS_INSTITUTION_ONLY_ONCE("Volunteer has already assessed the institution"),
    ASSESSMENT_ONLY_IF_INSTITUTION_HAS_FINISHED_ACTIVITIES("Institution does not have any finished activity"),
    ASSESSMENT_REQUIRES_REVIEW("To do an assessment have to write a review message"),
    ASSESSMENT_REVIEW_TOO_SHORT("To do an assessment have to write a review message longer than 10 characters"),
    ASSESSMENT_NOT_FOUND("Assessment not found with id %d"),
    REPORT_REQUIRES_JUSTIFICATION("To do a report have to write a justification shorter than 256 characters"),
    REPORT_ACTIVTIY_IS_ALREADY_REPORTED("The activity is already reported"),
    REPORT_AFTER_ACTIVTY_CLOSED("The activity period is already closed"),
    REPORT_NOT_FOUND("Report not found with id %d"),


    // Volunteer Profile
    VOLUNTEER_PROFILE_NOT_FOUND("Volunteer profile not found"),
    USER_NOT_VOLUNTEER("User is not a volunteer"),
    VOLUNTEER_PROFILE_SHORT_BIO_INVALID("Short bio: %s, is not valid"),
    VOLUNTEER_PROFILE_NUM_TOTAL_ENROLLMENTS_INVALID("Num total enrollments is not valid"),
    VOLUNTEER_PROFILE_NUM_TOTAL_PARTICIPATIONS_INVALID("Num total participations is not valid"),
    VOLUNTEER_PROFILE_NUM_TOTAL_ASSESSMENTS_INVALID("Num total assessments is not valid"),
    VOLUNTEER_PROFILE_AVERAGE_RATING_INVALID("Average rating is not valid"),
    VOLUNTEER_PROFILE_SHORT_BIO_LENGTH_INVALID("Short bio: %s, is not valid, it should have at least 10 characters"),
    VOLUNTEER_PROFILE_SELECTED_PARTICIPATION_NOT_EVALUATED("Selected participation not evaluated"),
    VOLUNTEER_PROFILE_INVALID_SELECTED_PARTICIPATIONS("Selected participations are not valid"),
    VOLUNTEER_PROFILE_DTO_INVALID("Volunteer Profile Dto is not valid"),

    // Institution Profile
    INSTITUTION_NULL("Institution cannot be null"),
    INSTITUTION_PROFILE_NOT_FOUND("Institution profile not found"),
    INSTITUTION_HAS_PROFILE("Institution profile already exists"),
    SHORT_DESCRIPTION_TOO_SHORT("Short description is too short. Minimum length is %s characters"),
    NEGATIVE_NUMBER_OF_MEMBERS("Number of members cannot be negative"),
    NEGATIVE_NUMBER_OF_ACTIVITIES("Number of activities cannot be negative"),
    NEGATIVE_NUMBER_OF_ASSESSMENTS("Number of assessments cannot be negative"),
    NEGATIVE_NUMBER_OF_VOLUNTEERS("Number of volunteers cannot be negative"),
    INSUFFICIENT_SELECTED_ASSESSMENTS("Insufficient selected assessments. Minimum percentage is %s%%"),
    INSUFFICIENT_RECENT_ASSESSMENTS("Insufficient recent assessments. Minimum percentage is %s%% of most recent assessments"),

    
    // suggestions
    SUGGESTION_NAME_INVALID("Activity Suggestion Name: %s, is not valid"),
    SUGGESTION_REGION_NAME_INVALID("Region Name: %s, is not valid"),
    SUGGESTION_DESCRIPTION_INVALID("Activity Suggestion description: %s, is not valid"), // verify
    SUGGESTION_INVALID_DATE("Date format for %s is invalid"),
    SUGGESTION_APPLICATION_DEADLINE_AFTER_START("Activity Suggestion deadline is after start"),
    SUGGESTION_START_AFTER_END("Activity Suggestion start is after end"),
    SUGGESTION_MADE_BY_SAME_VOLUNTEER("Activity Suggestion Already made by same volunteer."),
    SUGGESTION_LENGTH_TOO_SHORT("Activity Suggestion Description too short."),
    SUGGESTION_DEADLINE_TOO_CLOSE("Activity Suggestion Deadline is not at least 7 days after creation date."),
    SUGGESTION_SHOULD_HAVE_ONE_TO_FIVE_PARTICIPANTS("Activity Suggestion should have one to five participants"),

    ;

    public final String label;

    ErrorMessage(String label) {
        this.label = label;
    }
}