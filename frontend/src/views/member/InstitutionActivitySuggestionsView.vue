<template>
  <v-card class="table">
    <v-data-table
      :headers="headers"
      :items="activitySuggestions"
      :search="search"
      disable-pagination
      :hide-default-footer="true"
      :mobile-breakpoint="0"
      data-cy="InstitutionActivitySuggestionsTable"
    >
      <template v-slot:item.institutionName="{ item }">
        {{ institutionName() }}
      </template>
      <template v-slot:item.action="{ item }">
        <div class="d-flex flex-row align-center">
          <v-tooltip bottom v-if="item.state === 'IN_REVIEW' || item.state === 'REJECTED'">
            <template v-slot:activator="{ on }">
              <v-icon
                v-on = "on"
                small
                class="mb-2 green--text action-button" 
                @click="approveActivity(item)"
                data-cy="ApproveButton"
              >
                mdi-thumb-up
              </v-icon>
            </template>
            <span>Approve</span>
          </v-tooltip>
          <v-tooltip bottom v-if="item.state === 'IN_REVIEW' || item.state === 'APPROVED'">
            <template v-slot:activator="{ on }">
              <v-icon 
                v-on = "on"
                small 
                class="mb-2 red--text action-button" 
                @click="rejectActivity(item)"
                data-cy="RejectButton"
              >
                mdi-thumb-down
              </v-icon>
            </template>
            <span>Reject</span>
          </v-tooltip>
        </div>
      </template>
      <template v-slot:top>
        <v-card-title>
          <v-text-field
            v-model="search"
            append-icon="search"
            label="Search"
            class="mx-2"
          />
        </v-card-title>
      </template>
    </v-data-table>
  </v-card>
</template>

<script lang="ts">
import { Component, Vue } from 'vue-property-decorator';
import Institution from '@/models/institution/Institution';
import RemoteServices from '@/services/RemoteServices';
import ActivitySuggestion from '@/models/activitySuggestion/ActivitySuggestion'

@Component({
  components: {
  },
})
export default class InstitutionActivitySuggestionsView extends Vue {
  activitySuggestions: ActivitySuggestion[] = [];
  institution: Institution = new Institution();
  search: string = '';
  headers: object = [
    {
      text: 'Name',
      value: 'name',
      align: 'left',
      width: '10%',
    },
    {
      text: 'Institution',
      value: 'institutionName',
      align: 'left',
      width: '10%',
    },
    {
      text: 'Description',
      value: 'description',
      align: 'left',
      width: '30%',
    },
    {
      text: 'Region',
      value: 'region',
      align: 'left',
      width: '5%',
    },
    {
      text: 'Participants Limit',
      value: 'participantsNumberLimit',
      align: 'left',
      width: '5%',
    },
    {
      text: 'Start Date',
      value: 'formattedStartingDate',
      align: 'left',
      width: '5%',
    },
    {
      text: 'End Date',
      value: 'formattedEndingDate',
      align: 'left',
      width: '5%',
    },
    {
      text: 'Application Deadline',
      value: 'formattedApplicationDeadline',
      align: 'left',
      width: '5%',
    },
    {
      text: 'Creation Date',
      value: 'creationDate',
      align: 'left',
      width: '5%',
    },
    {
      text: 'State',
      value: 'state',
      align: 'left',
      width: '5%',
    },
    {
      text: 'Action',
      value: 'action',
      align: 'left',
      width: '5%',
    }
  ];

  async created() {
    await this.$store.dispatch('loading');
    try {
      let userId = this.$store.getters.getUser.id;
      this.institution = await RemoteServices.getInstitution(userId);
      let institutionId = this.institution.id;
      this.activitySuggestions = await RemoteServices.getActivitySuggestions(institutionId ?? 0);

    } catch (error) {
      await this.$store.dispatch('error', error);
    }
    await this.$store.dispatch('clearLoading');
  }

  institutionName() {
    return this.institution.name;
  }

  async approveActivity(item: ActivitySuggestion) {
    if (item.id == null) {
      return;
    }
    try {
      await RemoteServices.approveActivitySuggestion(item.id); 
      item.state = 'APPROVED';
    } catch (error) {
      this.$store.dispatch('error', error);
    }
  }

  async rejectActivity(item: ActivitySuggestion) {
    if (item.id == null) {
      return;
    }
    try {
      await RemoteServices.rejectActivitySuggestion(item.id); 
      item.state = 'REJECTED';
    } catch (error) {
      this.$store.dispatch('error', error);
    }
  }

}
</script>

<style lang="scss" scoped>
.date-fields-container {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.date-fields-row {
  display: flex;
  gap: 16px;
  margin-top: 8px;
}
</style>

