<template>
  <div class="container">
    <p v-if="!hasVolunteerProfile" style="color: rgb(112, 128, 144); margin-top: 50px;">
        You haven't created your profile yet! Please create your profile to get started.
    </p>
    <v-btn v-if="!hasVolunteerProfile" color="primary" dark @click="newVolunteerProfile" data-cy="newVolunteerProfile"
      >Create My Profile </v-btn
    >
    <div v-if="hasVolunteerProfile">
      <h1>Volunteer: {{ volunteerName }}</h1>
      <div class="text-description">
        <p><strong>Short Bio: </strong> {{ shortBio }}</p>
      </div>
      <div class="stats-container">
        <div class="items">
          <div ref="volunteerId" class="icon-wrapper">
            <span>{{ totalEnrollments }}</span>
          </div>
          <div class="project-name">
            <p>Total Enrollments</p>
          </div>
        </div>
      </div>
      <div>
        <h2>Selected Participations</h2>
        <div v-if="atLeastOneParticipation">
          <v-card class="table">
            <v-data-table
              :headers="headers"
              :search="search"
              disable-pagination
              :hide-default-footer="true"
              :mobile-breakpoint="0"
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
          </v-card>
        </div>
        <div v-else style="color: rgb(112, 128, 144); margin-top: 50px;">
          <p>You haven't selected any participations yet!</p>
        </div>
      </div>
    </div>
    <volunteerProfile-dialog
    v-if="currentVolunteerProfile && editVolunteerProfileDialog"
    v-model="editVolunteerProfileDialog"
    v-on:close-volunteerProfile-dialog="onCloseVolunteerProfileDialog"
  ></volunteerProfile-dialog>
  </div>
</template>

<script lang="ts">
import { Component, Vue } from 'vue-property-decorator';
import RemoteServices from "@/services/RemoteServices";
import Participation from "@/models/participation/Participation";
import Activity from "@/models/activity/Activity";
import VolunteerProfile from "@/models/profile/VolunteerProfile";
import VolunteerProfileDialog from "@/views/profile/VolunteerProfileDialog.vue";

@Component({
  components: {
    'volunteerProfile-dialog': VolunteerProfileDialog,
  }
})
export default class VolunteerProfileView extends Vue {
  userId: number = 0;
  volunteerName: string = '';
  selectedParticipations: Participation[] = [];
  shortBio: string = '';  
  totalEnrollments: number = 0;
  atLeastOneParticipation: boolean = false;

  activities: Activity[] = [];

  search: string = '';
  currentVolunteerProfile: VolunteerProfile | null = null;
  hasVolunteerProfile: boolean = true;
  editVolunteerProfileDialog: boolean = false;
  headers: object = [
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
      width: '20%',
    },
    {
      text: 'Review',
      value: 'memberReview',
      align: 'left',
      width: '40%',
    }
  ];

  async created() {
    await this.$store.dispatch('loading');

    try {
      this.userId = Number(this.$route.params.id);
      this.activities = await RemoteServices.getActivities();
      this.currentVolunteerProfile = this.$store.getters.getVolunteerProfile;
      
      if (this.currentVolunteerProfile != null && this.currentVolunteerProfile.volunteer.id == this.userId) {
        this.currentVolunteerProfile = await RemoteServices.getVolunteerProfile(this.userId);
        this.hasVolunteerProfile = this.currentVolunteerProfile !== null;
        this.volunteerName = this.currentVolunteerProfile?.volunteer.name || '';
        this.shortBio = this.currentVolunteerProfile?.shortBio || '';
        this.totalEnrollments = this.currentVolunteerProfile?.numTotalEnrollments || 0; 
        if (this.currentVolunteerProfile?.selectedParticipations) {
          this.atLeastOneParticipation = this.currentVolunteerProfile.selectedParticipations.length > 0;
        }
      }
      else{
        this.hasVolunteerProfile = false;
      } 
    } catch (error) {
      await this.$store.dispatch('error', error);
    }
    await this.$store.dispatch('clearLoading');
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

  newVolunteerProfile() {
    this.currentVolunteerProfile = new VolunteerProfile();
    this.editVolunteerProfileDialog = true;
  } 

  onSaveVolunteerProfile(volunteerProfile: VolunteerProfile) {
    this.currentVolunteerProfile = volunteerProfile;
    this.editVolunteerProfileDialog = false;
  }

  onCloseVolunteerProfileDialog() {
    this.currentVolunteerProfile = null;
    this.editVolunteerProfileDialog = false;
  }

}
</script>

<style lang="scss" scoped>
.stats-container {
  display: flex;
  flex-direction: row;
  flex-wrap: wrap;
  justify-content: center;
  align-items: stretch;
  align-content: center;
  height: 100%;

  .items {
    background-color: rgba(255, 255, 255, 0.75);
    color: #696969;
    border-radius: 5px;
    flex-basis: 25%;
    margin: 20px;
    cursor: pointer;
    transition: all 0.6s;
  }
}

.icon-wrapper,
.project-name {
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-wrapper {
  font-size: 100px;
  transform: translateY(0px);
  transition: all 0.6s;
}

.icon-wrapper {
  align-self: end;
}

.project-name {
  align-self: start;
}

.project-name p {
  font-size: 24px;
  font-weight: bold;
  letter-spacing: 2px;
  transform: translateY(0px);
  transition: all 0.5s;
}

.items:hover {
  border: 3px solid black;

  & .project-name p {
    transform: translateY(-10px);
  }

  & .icon-wrapper i {
    transform: translateY(5px);
  }
}

.text-description {
  display: block;
  padding: 1em;
}
</style>