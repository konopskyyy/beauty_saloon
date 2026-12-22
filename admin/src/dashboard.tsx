import { Title, useGetList } from 'react-admin';
import type { UserRecord } from './users';
import type { AiAccountRecord } from './aiAccounts';

const cardStyle: React.CSSProperties = {
  flex: '1 1 200px',
  background: '#fffaf5',
  border: '1px solid #ead8ca',
  borderRadius: '16px',
};

const valueStyle: React.CSSProperties = {
  fontSize: '36px',
  fontWeight: 600,
  color: '#6f452f',
  margin: '8px 0 0',
};

function Metric({ label, total }: { label: string; total: number | undefined }) {
  return (
    <div style={cardStyle}>
      <div style={{ padding: '20px 24px' }}>
        <div style={{ fontSize: '12px', letterSpacing: '0.12em', textTransform: 'uppercase', color: '#8a5a44' }}>
          {label}
        </div>
        <p style={valueStyle}>{total ?? '—'}</p>
      </div>
    </div>
  );
}

export const Dashboard = () => {
  const { total: totalUsers } = useGetList<UserRecord>('users', {
    pagination: { page: 1, perPage: 1 },
    sort: { field: 'id', order: 'ASC' },
    filter: {},
  });
  const { total: totalAdmins } = useGetList<UserRecord>('users', {
    pagination: { page: 1, perPage: 1 },
    sort: { field: 'id', order: 'ASC' },
    filter: { role: 'ADMIN' },
  });
  const { total: totalActive } = useGetList<UserRecord>('users', {
    pagination: { page: 1, perPage: 1 },
    sort: { field: 'id', order: 'ASC' },
    filter: { active: true },
  });
  const { total: totalAiAccounts } = useGetList<AiAccountRecord>('ai-accounts', {
    pagination: { page: 1, perPage: 1 },
    sort: { field: 'id', order: 'ASC' },
    filter: {},
  });

  return (
    <>
      <Title title="Beauty Saloon - Panel administratora" />
      <h1 style={{ fontFamily: 'Georgia, serif', color: '#2a211c', margin: '0 0 24px' }}>
        Przegląd systemu
      </h1>
      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '16px' }}>
        <Metric label="Wszyscy użytkownicy" total={totalUsers} />
        <Metric label="Administratorzy" total={totalAdmins} />
        <Metric label="Aktywne konta" total={totalActive} />
        <Metric label="Konta AI" total={totalAiAccounts} />
      </div>
      <div style={{ ...cardStyle, marginTop: '24px', padding: '20px 24px', flex: 'none' }}>
        <p style={{ color: '#6f6258', margin: 0 }}>
          W menu możesz zarządzać użytkownikami oraz kontami dostawców AI (klucze są szyfrowane w
          bazie i widoczne tylko jako maska).
        </p>
      </div>
    </>
  );
};
