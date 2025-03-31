<template>
  <v-dialog v-model="dialog" persistent width="1300">
    <v-card>
      <v-card-title>
        <span class="headline">
          {{
            editVolunteerProfile && editVolunteerProfile.id === null
              ? 'New Volunteer Profile'
              : 'Edit Volunteer Profile'
          }}
        </span>
      </v-card-title>
      <v-card-text>
        <v-form ref="form" lazy-validation>
          <v-row>
            <v-col cols="12" sm="6" md="4">
              <v-text-field
                label="*Short Bio"
                :rules="[(v) => !!v || 'Short Bio is required: 10 characters minimum']"
                required
                v-model="editVolunteerProfile.shortBio"
                data-cy="shortBioInput"
              ></v-text-field>
            </v-col>
            <!-- Tabela de Participações -->
            <v-col cols="12">
              <h2>Selected Participations</h2>
              <v-data-table
                v-model="selectedParticipations"
                :headers="headers"
                :search="search"
                :items="participations"
                dense
                class="elevation-1"
                item-value="id" 
                show-select
              >
                <template v-slot:item.activityName="{ item }">
                  {{ activityName(item) }}
                </template>

                <template v-slot:item.institutionName="{ item }">
                  {{ institutionName(item) }}
                </template>

                <template v-slot:item.memberRating="{ item }">
                  {{ getMemberRating(item) }}
                </template>

                <template v-slot:item.review="{ item }">
                  {{ item.memberReview }}
                </template>

                <template v-slot:item.acceptanceDate="{ item }">
                  {{ ISOtoString(item.acceptanceDate) }}
                </template>
                <template v-slot:top>
                <v-card-title>
                  <v-text-field
                    v-model="search"
                    append-icon="search"
                    label="Search"
                    class="mx-2"
                  />
                  <v-spacer />
                </v-card-title>
              </template>
              </v-data-table>
            </v-col>
          </v-row>
        </v-form>
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn
          color="blue-darken-1"
          variant="text"
          @click="$emit('close-volunteerProfile-dialog')"
        >
          Close
        </v-btn>
        <v-btn
        v-if= "canSave"
          color="blue-darken-1"
          variant="text"
          @click="createVolunteerProfile"
          data-cy="createButton"
        >
          Create 
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script lang="ts">
import { Vue, Component, Prop, Model } from 'vue-property-decorator';
import Activity from '@/models/activity/Activity';
import RemoteServices from '@/services/RemoteServices';
import VueCtkDateTimePicker from 'vue-ctk-date-time-picker';
import 'vue-ctk-date-time-picker/dist/vue-ctk-date-time-picker.css';
import { ISOtoString } from '@/services/ConvertDateService';
import VolunteerProfile from '@/models/profile/VolunteerProfile';
import Participation from '@/models/participation/Participation';

Vue.component('VueCtkDateTimePicker', VueCtkDateTimePicker);
@Component({
  methods: { ISOtoString },
})
export default class VolunteerProfileDialog extends Vue {
  @Model('dialog', Boolean) dialog!: boolean;
  @Prop({ type: VolunteerProfile, required: true }) readonly volunteerProfile!: VolunteerProfile;
  
  search: string = '';
  editVolunteerProfile: VolunteerProfile = new VolunteerProfile();
  participations!: Participation[];
  activities!: Activity[];
  selectedParticipations: Participation[] = [];

  cypressCondition: boolean = false;

  headers: object = [
    {
      text: '',
      value: '',
      align: 'left',
      width: '5%',
    },
    {
      text: 'Activity Name',
      value: 'activityName',
      align: 'left',
      width: '20%',
    },
    {
      text: 'Institution',
      value: 'institutionName',
      align: 'left',
      width: '20%',
    },
    {
      text: 'Rating',
      value: 'memberRating',
      align: 'left',
      width: '10%',
    },
    {
      text: 'Review',
      value: 'memberReview',
      align: 'left',
      width: '40%',
    }, 
    {
      text: 'Acceptance Date',
      value: 'acceptanceDate',
      align: 'left',
      width: '10%',
    },
  ];

  async created() {
    this.editVolunteerProfile = new VolunteerProfile(this.volunteerProfile);
    this.participations = await RemoteServices.getVolunteerParticipations();
    this.activities = await RemoteServices.getActivities();
  }

  get canSave(): boolean {
    return (
      this.cypressCondition ||
      (!!this.editVolunteerProfile.shortBio &&
        this.editVolunteerProfile.shortBio.length > 10)
      );
  }

  async createVolunteerProfile() {
    if ((this.$refs.form as Vue & { validate: () => boolean }).validate()) {
      try {
        let result;
        if (this.canSave) {
          this.editVolunteerProfile.selectedParticipations = this.selectedParticipations;
          result = await RemoteServices.createVolunteerProfile(
          this.editVolunteerProfile)
          this.$emit('save-volunteerProfile', result);
          this.$emit('close-volunteerProfile-dialog');
        }
      } catch (error) {
        await this.$store.dispatch('error', error);
      }
    }
  }

  activityName(participation: Participation) {
    return this.activities.find(activity => activity.id == participation.activityId)?.name;
  }

  institutionName(participation: Participation) {
    let activity = this.activities.find(activity => activity.id == participation.activityId);
    return activity?.institution.name;
  }

  getMemberRating(participation: Participation): string {
    if (
      !participation ||
      participation.memberRating == null
    ) {
      return '';
    }
    return this.convertToStars(participation.memberRating);
  }

  convertToStars(rating: number): string {
    const fullStars = '★'.repeat(Math.floor(rating));
    const emptyStars = '☆'.repeat(Math.floor(5 - rating));
    return `${fullStars}${emptyStars} ${rating}/5`;
  }

}

</script>

<style scoped lang="scss"></style>
