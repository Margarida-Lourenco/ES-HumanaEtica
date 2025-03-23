import { ISOtoString } from '@/services/ConvertDateService';
import Institution from '@/models/institution/Institution';
import Volunteer from '@/models/volunteer/Volunteer';

export default class Activity {
  id: number | null = null;
  name!: string;
  description!: string;
  region!: string;
  creationDate!: string;
  applicationDeadline!: string;
  startingDate!: string;
  endingDate!: string;
  participantsNumberLimit!: number;
  state!: string;
  institutionName!: string;
  institutionId!: number;
  volunteer!: Volunteer;
  
  formattedEndingDate!: string;
  formattedStartingDate!: string;
  formattedApplicationDeadline!: string;

  constructor(jsonObj?: Activity) {
    if (jsonObj) {
      this.id = jsonObj.id;
      this.name = jsonObj.name;
      this.region = jsonObj.region;
      this.participantsNumberLimit = jsonObj.participantsNumberLimit;
      this.institutionName = jsonObj.institutionName;
      this.institutionId = jsonObj.institutionId;
      this.volunteer = jsonObj.volunteer;
      this.state = jsonObj.state;
      this.creationDate = ISOtoString(jsonObj.creationDate);
      this.description = jsonObj.description;
      this.startingDate = jsonObj.startingDate;
      if (jsonObj.startingDate)
        this.formattedStartingDate = ISOtoString(jsonObj.startingDate);
      this.endingDate = jsonObj.endingDate;
      if (jsonObj.endingDate)
        this.formattedEndingDate = ISOtoString(jsonObj.endingDate);
      this.applicationDeadline = jsonObj.applicationDeadline;
      if (jsonObj.applicationDeadline)
        this.formattedApplicationDeadline = ISOtoString(
          jsonObj.applicationDeadline,
        );
    }
  }
}