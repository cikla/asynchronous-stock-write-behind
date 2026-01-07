import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    stages: [
        { duration: '10s', target: 1000 }, // Ramp up to 1000 users over 10 seconds
        { duration: '20s', target: 1000 }, // Stay at 1000 users for 20 seconds
        { duration: '5s', target: 0 },     // Ramp down
    ],
};

export default function () {
    const url = 'http://localhost:8080/api/sale/redis/1';
    const params = {
        headers: {
            'Content-Type': 'application/json',
        },
    };

    const res = http.post(url, {}, params);

    check(res, {
        'status is 200': (r) => r.status === 200,
        'status is 500': (r) => r.status === 500,
    });
    sleep(1);
}
