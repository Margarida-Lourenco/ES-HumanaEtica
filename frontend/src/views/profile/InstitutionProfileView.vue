<template>
  <div class="container">
    <!-- TODO: Add creation button here (only if there is no profile) -->
    <div v-if="institution">
      <h1>Institution: {{ institution.name }}</h1>
      <div class="text-description">
        <p><strong>Short Description: </strong> {{ institution.shortDescription }}</p>
      </div>
      <div class="stats-container">
        <div class="items">
          <div ref="institutionId" class="icon-wrapper">
            <span>{{ institution.totalMembers || 0 }}</span>
          </div>
          <div class="project-name">
            <p>Total Members</p>
          </div>
        </div>
        <div class="items">
          <div class="icon-wrapper">
            <span>{{ institution.totalProjects || 0 }}</span>
          </div>
          <div class="project-name">
            <p>Total Projects</p>
          </div>
        </div>
        <div class="items">
          <div class="icon-wrapper">
            <span>{{ institution.totalAssessments || 0 }}</span>
          </div>
          <div class="project-name">
            <p>Total Assessments</p>
          </div>
        </div>
     </div>

      <div>
        <h2>Selected Assessments</h2>
        <div>
          <v-card class="table">
            <v-data-table
              :headers="headers"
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
    </div>
  </div>
</template>

<script lang="ts">
import { Component, Vue } from 'vue-property-decorator';
import { ISOtoString } from "../../services/ConvertDateService";
import RemoteServices from '@/services/RemoteServices';
import Institution from '@/models/institution/Institution';
import Assessment from '@/models/assessment/Assessment';

@Component({
  methods: { ISOtoString },
  components: {
  }
})
export default class InstitutionProfileView extends Vue {
  institutionId: number = 0;
  institution: Institution | null = null;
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
      this.institutionId = Number(this.$route.params.id);
      await this.fetchInstitutionProfile();
      await this.fetchInstitutionAssessments();
    } catch (error) {
      await this.$store.dispatch('error', error);
    }
    await this.$store.dispatch('clearLoading');
  }

  async fetchInstitutionProfile() {
    if (this.institutionId) {
      try {
        this.institution = await RemoteServices.getInstitution(this.institutionId);
      } catch (error) {
        console.error('Error fetching institution profile:', error);
      }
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