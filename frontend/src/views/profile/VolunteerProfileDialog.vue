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
            <v-col cols="12">
              <v-text-field
                label="*Number of Total Enrollments"
                :rules="[
                    (v) =>
                      isNumberValid(v) ||
                      'Number of total enrollments is required',
                  ]"

                required
                v-model="editVolunteerProfile.numTotalEnrollments"
                data-cy="numTotalEnrollmentsInput"
              ></v-text-field>
            </v-col>
            <v-col cols="12">
              <v-text-field
                label="*Number of Total Participations"
                :rules="[
                    (v) =>
                      isNumberValid(v) ||
                      'Number of total participations is required',
                  ]"
                required
                v-model="editVolunteerProfile.numTotalParticipations"
                data-cy="numTotalParticipationsInput"
              ></v-text-field>
            </v-col>
            <v-col cols="12">
              <v-text-field
                label="*Number of Total Assessments"
                :rules="[
                    (v) =>
                      isNumberValid(v) ||
                      'Number of total assessments is required',
                  ]"
                required
                v-model="editVolunteerProfile.numTotalAssessments"
                data-cy="numTotalAssessmentsInput"
              ></v-text-field>
            </v-col>
            <v-col cols="12" sm="6">
              <v-select
                label="Participations"
                v-model="editVolunteerProfile.selectedParticipations"
                :items="participations"
                multiple
                return-object
                item-text="completeName"
                item-value="id"
                required
              />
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
        v-if= "editVolunteerProfile.shortBio && editVolunteerProfile.shortBio.length > 10"
          color="blue-darken-1"
          variant="text"
          @click="$emit('close-volunteerProfile-dialog')"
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
  @Prop({ type: Activity, required: true }) readonly activity!: Activity;
  @Prop({ type: VolunteerProfile, required: true }) readonly volunteerProfile!: VolunteerProfile;
  @Prop({ type: Array, required: true }) readonly participations!: Participation[];

  editVolunteerProfile: VolunteerProfile = new VolunteerProfile();

  cypressCondition: boolean = false;

  async created() {
    this.editVolunteerProfile = new VolunteerProfile(this.volunteerProfile);
  }

  isNumberValid(value: any) {
    if (!/^\d+$/.test(value)) return false;
    const parsedValue = parseInt(value);
    return parsedValue >= 0;
  }

  get canSave(): boolean {
    return (
      this.cypressCondition ||
      (!!this.editVolunteerProfile.shortBio &&
        !!this.editVolunteerProfile.numTotalEnrollments &&
        !!this.editVolunteerProfile.numTotalParticipations &&
        !!this.editVolunteerProfile.numTotalAssessments
      )
    );
  }

  /* async createVolunteerProfile() {
    if ((this.$refs.form as Vue & { validate: () => boolean }).validate()) {
      try {
        const result =
          await RemoteServices.createVolunteerProfile(
            this.editVolunteerProfile,
          )
        this.$emit('save-volunteerProfile', result);
      } catch (error) {
        await this.$store.dispatch('error', error);
      }
    }
  } */
}
</script>

<style scoped lang="scss"></style>
