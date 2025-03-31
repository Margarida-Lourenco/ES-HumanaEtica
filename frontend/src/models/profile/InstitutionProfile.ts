import Institution from "@/models/institution/Institution";
import Assessment from "@/models/assessment/Assessment";

export default class InstitutionProfile {
    id: number | null = null;
    institution!: Institution 
    name: string | null = null;
    shortDescription: string | null = null;
    totalMembers: number | null = null;
    selectedAssesments: Assessment[] = [];

    constructor(jsonObj?: InstitutionProfile){
        if (jsonObj) {
            this.id = jsonObj.id;
            this.institution = jsonObj.institution;
            this.name = jsonObj.name;
            this.shortDescription = jsonObj.shortDescription;
            this.totalMembers = jsonObj.totalMembers;
            this.selectedAssesments = jsonObj.selectedAssesments;
        }
    }
}
