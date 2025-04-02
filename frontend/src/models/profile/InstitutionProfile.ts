import Institution from "@/models/institution/Institution";
import Assessment from "@/models/assessment/Assessment";

export default class InstitutionProfile {
    id: number | null = null;
    institution!: Institution 
    name: string | null = null;
    shortDescription: string | null = null;
    numMembers: number | null = null;
    numActivities: number | null = null;
    numVolunteers: number | null = null;
    numAssessments: number | null = null;
    averageRating: number | null = null;
    selectedAssessments: Assessment[] = [];

    constructor(jsonObj?: InstitutionProfile){
        if (jsonObj) {
            this.id = jsonObj.id;
            this.institution = jsonObj.institution;
            this.name = jsonObj.name;
            this.shortDescription = jsonObj.shortDescription;
            this.numMembers = jsonObj.numMembers;
            this.numActivities = jsonObj.numActivities;
            this.numVolunteers = jsonObj.numVolunteers;
            this.numAssessments = jsonObj.numAssessments;
            this.averageRating = jsonObj.averageRating;
            this.selectedAssessments = jsonObj.selectedAssessments;
        }
    }
}
