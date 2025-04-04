<template>
  <div class="container">
    <div v-if="institution && institutionProfile">
      <h1>Institution: {{ institution.name }}</h1>
      <div class="text-description" data-cy="profile-description">
        <p><strong>Short Description: </strong> <span style="word-wrap: break-word; word-break: break-word; max-width: 90%;">{{ institutionProfile.shortDescription }}</span></p>
      </div>
      <div class="stats-container">
        <div class="items">
          <div ref="institutionId" class="icon-wrapper" data-cy="institution-num-members">
            <span>{{ institutionProfile.numMembers || 0 }}</span>
          </div>
          <div class="project-name">
            <p>Total Members</p>
          </div>
        </div>
        <div class="items">
          <div class="icon-wrapper" data-cy="institution-num-activities">
            <span>{{ institutionProfile.numActivities || 0 }}</span>
          </div>
          <div class="project-name">
            <p>Total Activities</p>
          </div>
        </div>
        <div class="items">
          <div class="icon-wrapper" data-cy="institution-num-volunteers">
            <span>{{ institutionProfile.numVolunteers || 0 }}</span>
          </div>
          <div class="project-name" data-cy="institution-num-volunteers">
            <p>Total Volunteers</p>
          </div>
        </div>
        <div class="items">
          <div class="icon-wrapper" data-cy="institution-num-assessments">
            <span>{{ institutionProfile.numAssessments || 0 }}</span>
          </div>
          <div class="project-name">
            <p>Total Assessments</p>
          </div>
        </div>
        <div class="items">
          <div class="icon-wrapper">
            <span>{{ institutionProfile.averageRating ? Number(institutionProfile.averageRating).toFixed(2) : 0 }}</span>
          </div>
          <div class="project-name">
            <p>Average Rating</p>
          </div>
        </div>
     </div>

      <div v-if="assessments.length > 0">
        <h2>Selected Assessments</h2>
        <div>
          <v-card class="table">
            <v-data-table
              :headers="headers"
              :items="assessments"
              :search="search"
              disable-pagination
              :hide-default-footer="true"
              :mobile-breakpoint="0"
              data-cy="institutionAssessmentsTable"
            >
              <template v-slot:item.reviewDate="{ item }">
                {{ ISOtoString(item.reviewDate) }}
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
      </div>
    </div>
    <div v-else class="no-profile">
      <h2>No institution profile found</h2>
      <p>Institution profile data is currently unavailable.</p>
      <v-btn
        color="primary"
        @click="openProfileDialogue"
        class="mt-4"
        data-cy="create-institution-profile-btn"
      >
        Create Institution Profile
      </v-btn>
    </div>
    
    <!-- Render dialog component only when it's needed -->
    <institution-profile-dialogue 
      v-if="showProfileDialogue"
      ref="profileDialogue"
      :institutionId="institutionId"
      :hasActivator="false" 
      @profile-created="onProfileCreated"
    />
  </div>
</template>

<script lang="ts">
import { Component, Vue } from 'vue-property-decorator';
import { ISOtoString } from "../../services/ConvertDateService";
import RemoteServices from '@/services/RemoteServices';
import Institution from '@/models/institution/Institution';
import Assessment from '@/models/assessment/Assessment';
import InstitutionProfileDialogue from './InstitutionProfileDialogue.vue';
import InstitutionProfile from '@/models/profile/InstitutionProfile';

@Component({
  methods: { ISOtoString },
  components: {
    InstitutionProfileDialogue
  }
})
export default class InstitutionProfileView extends Vue {
  institutionId: number = 0;
  institution: Institution | null = null;
  institutionProfile: InstitutionProfile | null = null;
  currentUser: any = null;
  showProfileDialogue: boolean = false;

  assessments: any[] = [];
  search: string = '';
  headers: object = [
    {
      text: 'Volunteer Name',
      value: 'volunteerName',
      align: 'left',
      width: '30%',
    },
    {
      text: 'Review',
      value: 'review',
      align: 'left',
      width: '30%',
    },
    {
      text: 'Review Date',
      value: 'reviewDate',
      align: 'left',
      width: '40%',
    }
  ];

  async created() {
    await this.$store.dispatch('loading');

    try {
      this.currentUser = this.$store.getters.getUser;
      this.institutionId = Number(this.$route.params.id);

      if (this.currentUser && this.currentUser.id) {
        await this.fetchInstitutionProfile();
      } else {
        console.error('No user found in store');
        await this.$store.dispatch('error', 'User not authenticated');
      }
      if (this.institutionId) {
        await this.fetchInstitutionAssessments();
      } else {
        console.error('No institution ID found');
        await this.$store.dispatch('error', 'Institution ID not found');
      }
    } catch (error) {
      await this.$store.dispatch('error', error);
    }
    await this.$store.dispatch('clearLoading');
  }

  async fetchInstitutionProfile() {
    try {
            this.institution = await RemoteServices.getInstitution(this.currentUser.id);
      this.institutionProfile = await RemoteServices.getInstitutionProfile(this.institutionId);
    } catch (error) {
      console.error('Error fetching institution profile:', error);
    }
  }

  async fetchInstitutionAssessments() {
    if (this.institutionId) {
      try {
        this.assessments = await RemoteServices.getInstitutionAssessments(this.institutionId);
      } catch (error) {
        console.error('Error fetching institution assessments:', error);
      }
    }
  }
  
  openProfileDialogue() {
    this.showProfileDialogue = true;
    this.$nextTick(() => {
      const dialogueRef = this.$refs.profileDialogue as Vue & { openDialogue: () => void };
      if (dialogueRef) {
        dialogueRef.openDialogue();
      }
    });
  }
  
  async onProfileCreated(profile: any) {
    // Update the local state with the newly created profile
    if (profile) {
      await this.fetchInstitutionProfile();
    }
    this.showProfileDialogue = false;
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

.no-profile {
  text-align: center;
  margin: 50px auto;
  max-width: 500px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 5px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}
</style>