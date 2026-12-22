import {
  BooleanField,
  BooleanInput,
  Create,
  Datagrid,
  DateField,
  Edit,
  FunctionField,
  List,
  SelectInput,
  Show,
  SimpleForm,
  SimpleShowLayout,
  TextField,
  TextInput,
  required,
  minLength,
} from 'react-admin';

export interface UserRecord {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: 'USER' | 'ADMIN';
  active: boolean;
  createdAt: string;
}

const roleChoices = [
  { id: 'USER', name: 'Użytkownik' },
  { id: 'ADMIN', name: 'Administrator' },
];

const userFilters = [
  <TextInput key="q" source="q" label="Szukaj (e-mail / imię / nazwisko)" alwaysOn />,
  <SelectInput key="role" source="role" label="Rola" choices={roleChoices} />,
  <BooleanInput key="active" source="active" label="Aktywny" />,
];

const roleLabel = (record?: UserRecord) =>
  record?.role === 'ADMIN' ? 'Administrator' : 'Użytkownik';

export const UserList = () => (
  <List filters={userFilters} sort={{ field: 'email', order: 'ASC' }} perPage={10}>
    <Datagrid rowClick="show">
      <TextField source="id" label="ID" />
      <TextField source="email" label="E-mail" />
      <TextField source="firstName" label="Imię" />
      <TextField source="lastName" label="Nazwisko" />
      <FunctionField<UserRecord> label="Rola" render={(record) => roleLabel(record)} />
      <BooleanField source="active" label="Aktywny" />
      <DateField source="createdAt" label="Utworzono" showTime />
    </Datagrid>
  </List>
);

export const UserShow = () => (
  <Show>
    <SimpleShowLayout>
      <TextField source="id" label="ID" />
      <TextField source="email" label="E-mail" />
      <TextField source="firstName" label="Imię" />
      <TextField source="lastName" label="Nazwisko" />
      <FunctionField<UserRecord> label="Rola" render={(record) => roleLabel(record)} />
      <BooleanField source="active" label="Aktywny" />
      <DateField source="createdAt" label="Utworzono" showTime />
    </SimpleShowLayout>
  </Show>
);

export const UserCreate = () => (
  <Create>
    <SimpleForm>
      <TextInput source="email" label="E-mail" validate={[required()]} />
      <TextInput source="firstName" label="Imię" validate={[required()]} />
      <TextInput source="lastName" label="Nazwisko" validate={[required()]} />
      <TextInput
        source="password"
        label="Hasło"
        type="password"
        validate={[required(), minLength(8)]}
      />
      <SelectInput source="role" label="Rola" choices={roleChoices} validate={[required()]} />
      <BooleanInput source="active" label="Aktywny" defaultValue={true} />
    </SimpleForm>
  </Create>
);

export const UserEdit = () => (
  <Edit>
    <SimpleForm>
      <TextInput source="email" label="E-mail" validate={[required()]} />
      <TextInput source="firstName" label="Imię" validate={[required()]} />
      <TextInput source="lastName" label="Nazwisko" validate={[required()]} />
      <TextInput source="password" label="Nowe hasło (opcjonalnie)" type="password" validate={[minLength(8)]} />
      <SelectInput source="role" label="Rola" choices={roleChoices} validate={[required()]} />
      <BooleanInput source="active" label="Aktywny" />
    </SimpleForm>
  </Edit>
);
