import {
  BooleanField,
  BooleanInput,
  Create,
  Datagrid,
  DateField,
  Edit,
  List,
  SelectInput,
  Show,
  SimpleForm,
  SimpleShowLayout,
  TextField,
  TextInput,
  required,
} from 'react-admin';

export interface AiAccountRecord {
  id: number;
  name: string;
  provider: string;
  apiKeyMask: string;
  active: boolean;
  createdAt: string;
}

const providerChoices = [
  { id: 'OPENAI', name: 'OpenAI' },
  { id: 'ANTHROPIC', name: 'Anthropic' },
  { id: 'GEMINI', name: 'Gemini' },
  { id: 'AZURE_OPENAI', name: 'Azure OpenAI' },
  { id: 'OTHER', name: 'Inny' },
];

const filters = [
  <TextInput key="q" source="q" label="Szukaj (nazwa / dostawca)" alwaysOn />,
  <SelectInput key="provider" source="provider" label="Dostawca" choices={providerChoices} />,
  <BooleanInput key="active" source="active" label="Aktywne" />,
];

export const AiAccountList = () => (
  <List filters={filters} sort={{ field: 'name', order: 'ASC' }} perPage={10}>
    <Datagrid rowClick="show">
      <TextField source="id" label="ID" />
      <TextField source="name" label="Nazwa" />
      <TextField source="provider" label="Dostawca" />
      <TextField source="apiKeyMask" label="Klucz API (maskowany)" />
      <BooleanField source="active" label="Aktywne" />
      <DateField source="createdAt" label="Utworzono" showTime />
    </Datagrid>
  </List>
);

export const AiAccountShow = () => (
  <Show>
    <SimpleShowLayout>
      <TextField source="id" label="ID" />
      <TextField source="name" label="Nazwa" />
      <TextField source="provider" label="Dostawca" />
      <TextField source="apiKeyMask" label="Klucz API (maskowany)" />
      <BooleanField source="active" label="Aktywne" />
      <DateField source="createdAt" label="Utworzono" showTime />
    </SimpleShowLayout>
  </Show>
);

export const AiAccountCreate = () => (
  <Create>
    <SimpleForm>
      <TextInput source="name" label="Nazwa" validate={[required()]} />
      <SelectInput
        source="provider"
        label="Dostawca"
        choices={providerChoices}
        validate={[required()]}
      />
      <TextInput source="apiKey" label="Klucz API" type="password" validate={[required()]} />
      <BooleanInput source="active" label="Aktywne" defaultValue={true} />
    </SimpleForm>
  </Create>
);

export const AiAccountEdit = () => (
  <Edit>
    <SimpleForm>
      <TextInput source="name" label="Nazwa" validate={[required()]} />
      <SelectInput source="provider" label="Dostawca" choices={providerChoices} validate={[required()]} />
      <TextInput
        source="apiKey"
        label="Nowy klucz API (pozostaw puste, aby nie zmieniać)"
        type="password"
      />
      <BooleanInput source="active" label="Aktywne" />
    </SimpleForm>
  </Edit>
);
