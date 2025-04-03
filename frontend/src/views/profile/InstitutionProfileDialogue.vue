<template>
  <v-dialog v-model="dialog" max-width="800px" persistent>
    <template v-slot:activator="{ on }" v-if="hasActivator">
      <v-btn color="primary" v-on="on" data-cy="create-institution-profile-btn">
        Create Institution Profile
      </v-btn>
    </template>
    <v-card>
      <v-card-title>
        <span class="headline">Create Institution Profile</span>
      </v-card-title>
      <v-card-text>
        <v-container>
          <v-row>
            <v-col cols="12">
              <v-textarea
                v-model="shortDescription"
                label="Short Description"
                auto-grow
                outlined
                rows="3"
                counter="500"
                maxlength="500"
                data-cy="institution-short-description"
                :rules="[rules.required]"
              ></v-textarea>
            </v-col>
          </v-row>
          <v-row>
            <v-col cols="12">
              <h3>Select Assessments</h3>
              <v-data-table
                v-model="selectedAssessments"
                :headers="headers"
                :items="availableAssessments"
                :search="search"
                show-select
                item-key="id"
                class="elevation-1"
                data-cy="institution-assessments-table"
              >
                <template v-slot:top>
                  <v-text-field
                    v-model="search"
                    append-icon="search"
                    label="Search"
                    class="mx-2"
                  ></v-text-field>
                </template>
                <template v-slot:item.reviewDate="{ item }">
                  {{ ISOtoString(item.reviewDate) }}
                </template>
              </v-data-table>
            </v-col>
          </v-row>
        </v-container>
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn color="blue darken-1" text @click="closeDialog" data-cy="cancel-button">Cancel</v-btn>
        <v-btn 
          color="blue darken-1" 
          text 
          @click="createProfile" 
          :disabled="!isFormValid" 
          data-cy="create-profile-button"
        >
          Create
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script lang="ts">
import { Component, Prop, Vue, Watch, Emit } from 'vue-property-decorator';
import RemoteServices from '@/services/RemoteServices';
import Institution from '@/models/institution/Institution';
import Assessment from '@/models/assessment/Assessment';
import { ISOtoString } from "@/services/ConvertDateService";

@Component({
  methods: { ISOtoString }
})
export default class InstitutionProfileDialogue extends Vue {
  @Prop({ required: true }) institutionId!: number;
  @Prop({ default: true }) hasActivator!: boolean;
  
  dialog: boolean = false;
  shortDescription: string = '';
  availableAssessments: Assessment[] = [];
  selectedAssessments: Assessment[] = [];
  search: string = '';
  
  headers = [
    {
      text: 'Volunteer Name',
      value: 'volunteerName',
      align: 'left',
    },
    {
      text: 'Review',
      value: 'review',
      align: 'left',
    },
    {
      text: 'Review Date',
      value: 'reviewDate',
      align: 'left',
    }
  ];

  rules = {
    required: (value: string) => !!value || 'Required.',
  };

  get isFormValid(): boolean {
    const description = this.shortDescription.trim();
    return description.length > 10 && description.length <= 500;
  }

  async created() {
    await this.fetchAvailableAssessments();
  }

  async fetchAvailableAssessments() {
    try {
      this.availableAssessments = await RemoteServices.getInstitutionAssessments(this.institutionId);
    } catch (error) {
      console.error('Error fetching available assessments:', error);
    }
  }

  openDialogue(): void {
    this.dialog = true;
    this.fetchAvailableAssessments();
  }

  closeDialog() {
    this.dialog = false;
    this.shortDescription = '';
    this.selectedAssessments = [];
  }

  async createProfile() {
    if (!this.isFormValid) return;
    
    try {
      const profileData = {
        institutionId: this.institutionId,
        shortDescription: this.shortDescription,
        assessmentIds: this.selectedAssessments.map(assessment => assessment.id)
      };
      
      const createdProfile = await RemoteServices.createInstitutionProfile(profileData);
      this.profileCreated(createdProfile);
      this.closeDialog();
    } catch (error) {
      console.error('Error creating institution profile:', error);
    }
  }

  @Emit('profile-created')
  profileCreated(profile: any) {
    return profile;
  }
}
</script>

<style scoped>
.v-data-table {
  margin-top: 20px;
}
</style>
