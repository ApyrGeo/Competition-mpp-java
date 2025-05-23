import {API_URL} from './constants';

export function AddChallenge(challenge) {
    console.log('fetching challenge', JSON.stringify(challenge));

    let headers = new Headers();
    headers.append("Content-Type", "application/json");
    headers.append("Accept", "application/json");

    let antet = {
        method: 'POST',
        headers: headers,
        body: JSON.stringify(challenge),
        mode: 'cors'
    }

    return fetch(API_URL, antet)
        .then(status)
        .then(response => response.json())
        .catch(error => {
            console.log(error);
            return Promise.reject(error)
        });
}

export function RemoevChallenge(id){
    console.log('removing challenge', id);

    let headers = new Headers();
    headers.append("Content-Type", "application/json");
    headers.append("Accept", "application/json");

    let antet = {
        method: 'DELETE',
        headers: headers,
        mode: 'cors'
    }

    return fetch(API_URL + '/' + id, antet)
        .then(status)
        .catch(error => {
            console.log(error);
            return Promise.reject(error)
        });
}

export function EditChallenge(id, challenge) {
    console.log('editing challenge', id, JSON.stringify(challenge));

    let headers = new Headers();
    headers.append("Content-Type", "application/json");
    headers.append("Accept", "application/json");

    let antet = {
        method: 'PUT',
        headers: headers,
        body: JSON.stringify(challenge),
        mode: 'cors'
    }

    return fetch(API_URL + '/' + id, antet)
        .then(status)
        .then(response => response.json())
        .catch(error => {
            console.log(error);
            return Promise.reject(error)
        });
}

export function GetAll(){
    let headers = new Headers();
    headers.append("Content-Type", "application/json");
    headers.append("Accept", "application/json");

    let antet = {
        method: 'GET',
        headers: headers,
        mode: 'cors'
    }

    return fetch(API_URL, antet)
        .then(status)
        .then(response => response.json())
        .catch(error => {
            console.log(error);
            return Promise.reject(error)
        });
}

function status(response) {
    console.log('response status '+response.status);
    if (response.status >= 200 && response.status < 300) {
        return Promise.resolve(response)
    } else {
        return Promise.reject(new Error(response.statusText))
    }
}


