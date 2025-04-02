import Institution from "@/models/institution/Institution";
import Assessment from "@/models/assessment/Assessment";

export default class InstitutionProfile {
    id: number | null = null;
    institution!: Institution 
    name: string | null = null;
    shortDescription: string | null = null;
    totalMembers: number | null = null;
    totalActivities: number | null = null;
    totalVolunteers: number | null = null;
    totalAssesments: number | null = null;
    averageRating: number | null = null;
    selectedAssesments: Assessment[] = [];

    constructor(jsonObj?: InstitutionProfile){
        if (jsonObj) {
            this.id = jsonObj.id;
            this.institution = jsonObj.institution;
            this.name = jsonObj.name;
            this.shortDescription = jsonObj.shortDescription;
            this.totalMembers = jsonObj.totalMembers;
            this.totalActivities = jsonObj.totalActivities;
            this.totalVolunteers = jsonObj.totalVolunteers;
            this.totalAssesments = jsonObj.totalAssesments;
            this.averageRating = jsonObj.averageRating;
            this.selectedAssesments = jsonObj.selectedAssesments;
        }
    }
}
