import { readFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment
} from '@firebase/rules-unit-testing';
import {
  deleteDoc,
  doc,
  getDoc,
  setDoc,
  updateDoc
} from 'firebase/firestore';
import { afterAll, beforeAll, beforeEach, describe, it } from 'vitest';

const OWNER = 'owner-uid';
const STRANGER = 'stranger-uid';
const RULES_PATH = resolve(dirname(fileURLToPath(import.meta.url)), '../firestore.rules');

const profile = (uid = OWNER) => ({
  uid,
  fullName: 'Paul Osamo',
  email: 'paul@example.com',
  phone: '0700000000',
  age: '30',
  bloodGroup: 'O+',
  emergencyContact: '0711111111',
  allergies: 'None',
  conditions: 'None'
});

const appointment = (id = 'appt-1') => ({
  id,
  doctorId: 'dr-sarah-chen',
  doctorName: 'Dr. Sarah Chen',
  specialty: 'Cardiologist',
  hospital: 'Kenyatta National Hospital',
  date: '2027-01-15',
  time: '09:00',
  reason: 'Checkup',
  status: 'upcoming',
  createdAt: 1767225600000
});

const record = (id = 'rec-1') => ({
  id,
  title: 'Annual visit',
  type: 'visit',
  date: '2027-01-10',
  details: 'Routine checkup',
  doctorName: 'Dr. Sarah Chen'
});

const medication = (id = 'med-1') => ({
  id,
  name: 'Amlodipine',
  dosage: '5mg',
  frequency: 'Daily',
  times: ['08:00'],
  remainingDays: 14,
  notes: 'After breakfast',
  reminderEnabled: true,
  takenDates: []
});

const bill = (id = 'bill-1') => ({
  id,
  title: 'Demo consultation',
  amountKes: 2000,
  status: 'unpaid',
  createdAt: 1767225600000,
  demo: true
});

const doctor = {
  id: 'dr-sarah-chen',
  name: 'Dr. Sarah Chen',
  specialty: 'Cardiologist',
  experience: '12 yrs',
  rating: 4.8,
  reviews: 245,
  hospital: 'Kenyatta National Hospital',
  availability: 'Tomorrow',
  bio: 'Heart specialist'
};

/** @type {import('@firebase/rules-unit-testing').RulesTestEnvironment} */
let testEnv;

function ownerDb() {
  return testEnv.authenticatedContext(OWNER).firestore();
}

function strangerDb() {
  return testEnv.authenticatedContext(STRANGER).firestore();
}

function signedOutDb() {
  return testEnv.unauthenticatedContext().firestore();
}

async function seedOwnerData() {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await setDoc(doc(db, 'users', OWNER), profile());
    await setDoc(doc(db, 'users', OWNER, 'appointments', 'appt-1'), appointment());
    await setDoc(doc(db, 'users', OWNER, 'records', 'rec-1'), record());
    await setDoc(doc(db, 'users', OWNER, 'medications', 'med-1'), medication());
    await setDoc(doc(db, 'users', OWNER, 'bills', 'bill-1'), bill());
    await setDoc(doc(db, 'doctors', 'dr-sarah-chen'), doctor);
  });
}

beforeAll(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: 'demo-medcare',
    firestore: {
      rules: readFileSync(RULES_PATH, 'utf8')
    }
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
  await seedOwnerData();
});

afterAll(async () => {
  await testEnv.cleanup();
});

describe('users/{userId} profile', () => {
  it('lets the owner create a profile on first save', async () => {
    await testEnv.clearFirestore();
    await assertSucceeds(setDoc(doc(ownerDb(), 'users', OWNER), profile()));
  });

  it('lets the owner read and write their profile', async () => {
    const db = ownerDb();
    await assertSucceeds(getDoc(doc(db, 'users', OWNER)));
    await assertSucceeds(setDoc(doc(db, 'users', OWNER), profile()));
    await assertSucceeds(updateDoc(doc(db, 'users', OWNER), { phone: '0722222222' }));
  });

  it('lets the owner delete their profile', async () => {
    await assertSucceeds(deleteDoc(doc(ownerDb(), 'users', OWNER)));
  });

  it('blocks a second signed-in user from reading or writing the owner profile', async () => {
    const db = strangerDb();
    await assertFails(getDoc(doc(db, 'users', OWNER)));
    await assertFails(setDoc(doc(db, 'users', OWNER), profile(STRANGER)));
    await assertFails(updateDoc(doc(db, 'users', OWNER), { phone: '0733333333' }));
    await assertFails(deleteDoc(doc(db, 'users', OWNER)));
  });

  it('blocks signed-out users from reading or writing a profile', async () => {
    const db = signedOutDb();
    await assertFails(getDoc(doc(db, 'users', OWNER)));
    await assertFails(setDoc(doc(db, 'users', OWNER), profile()));
    await assertFails(updateDoc(doc(db, 'users', OWNER), { phone: '0744444444' }));
  });

  it('rejects a profile missing required fields', async () => {
    const incomplete = profile();
    delete incomplete.fullName;
    await assertFails(setDoc(doc(ownerDb(), 'users', OWNER), incomplete));
  });

  it('rejects creating a profile whose uid does not match the path', async () => {
    await testEnv.clearFirestore();
    await assertFails(setDoc(doc(ownerDb(), 'users', OWNER), profile(STRANGER)));
  });

  it('rejects changing the profile uid owner field', async () => {
    await assertFails(updateDoc(doc(ownerDb(), 'users', OWNER), { uid: STRANGER }));
  });

  it('rejects unexpected profile keys', async () => {
    await assertFails(setDoc(doc(ownerDb(), 'users', OWNER), { ...profile(), admin: true }));
  });
});

const collections = [
  {
    name: 'appointments',
    id: 'appt-1',
    valid: appointment,
    missingField: 'doctorId',
    ownerUpdate: { status: 'cancelled' }
  },
  {
    name: 'records',
    id: 'rec-1',
    valid: record,
    missingField: 'title',
    ownerUpdate: { details: 'Updated notes' }
  },
  {
    name: 'medications',
    id: 'med-1',
    valid: medication,
    missingField: 'name',
    ownerUpdate: { takenDates: ['2027-01-01'] }
  },
  {
    name: 'bills',
    id: 'bill-1',
    valid: bill,
    missingField: 'title',
    ownerUpdate: { status: 'demo_paid' }
  }
];

for (const collection of collections) {
  describe(`users/{userId}/${collection.name}`, () => {
    const path = (db, id = collection.id) =>
      doc(db, 'users', OWNER, collection.name, id);

    it('lets the owner read, write, update, and delete their documents', async () => {
      const db = ownerDb();
      await assertSucceeds(getDoc(path(db)));
      await assertSucceeds(setDoc(path(db, `${collection.id}-new`), collection.valid(`${collection.id}-new`)));
      await assertSucceeds(updateDoc(path(db), collection.ownerUpdate));
      await assertSucceeds(deleteDoc(path(db)));
    });

    it('blocks a second signed-in user from reading or writing the owner documents', async () => {
      const db = strangerDb();
      await assertFails(getDoc(path(db)));
      await assertFails(setDoc(path(db, `${collection.id}-stolen`), collection.valid(`${collection.id}-stolen`)));
      await assertFails(updateDoc(path(db), collection.ownerUpdate));
      await assertFails(deleteDoc(path(db)));
    });

    it('blocks signed-out users from reading or writing', async () => {
      const db = signedOutDb();
      await assertFails(getDoc(path(db)));
      await assertFails(setDoc(path(db, `${collection.id}-anon`), collection.valid(`${collection.id}-anon`)));
      await assertFails(updateDoc(path(db), collection.ownerUpdate));
    });

    it('rejects creating a document missing required fields', async () => {
      const incomplete = collection.valid(`${collection.id}-missing`);
      delete incomplete[collection.missingField];
      await assertFails(
        setDoc(path(ownerDb(), `${collection.id}-missing`), incomplete)
      );
    });

    it('rejects unexpected keys, including an owner field the app does not write', async () => {
      await assertFails(
        setDoc(path(ownerDb(), `${collection.id}-extra`), {
          ...collection.valid(`${collection.id}-extra`),
          uid: STRANGER
        })
      );
    });
  });
}

describe('doctors/{doctorId}', () => {
  it('lets a signed-in user read the directory', async () => {
    await assertSucceeds(getDoc(doc(ownerDb(), 'doctors', 'dr-sarah-chen')));
    await assertSucceeds(getDoc(doc(strangerDb(), 'doctors', 'dr-sarah-chen')));
  });

  it('blocks signed-out reads', async () => {
    await assertFails(getDoc(doc(signedOutDb(), 'doctors', 'dr-sarah-chen')));
  });

  it('blocks writes from signed-in users', async () => {
    await assertFails(setDoc(doc(ownerDb(), 'doctors', 'dr-new'), { ...doctor, id: 'dr-new' }));
    await assertFails(updateDoc(doc(ownerDb(), 'doctors', 'dr-sarah-chen'), { rating: 1 }));
    await assertFails(deleteDoc(doc(ownerDb(), 'doctors', 'dr-sarah-chen')));
  });
});
