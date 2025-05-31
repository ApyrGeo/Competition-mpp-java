import "./ChallengeComponent.css"
import {useState, useEffect} from "react";


function ChallengeComponent({challenge, HandleRemoveChallenge, HandleEditChallenge}) {

    const [ageGroup, setAgeGroup] = useState(challenge.ageGroup);
    const [challengeLength, setChallengeLength] = useState(challenge.challengeLength);
    const [toggledEdit, setToggledEdit] = useState(false);

    useEffect(() => {
        setAgeGroup(challenge.ageGroup);
        setChallengeLength(challenge.challengeLength);
    }, [challenge.ageGroup, challenge.challengeLength]);

    const HandleDeleteButtonClick = (event) => {
        event.preventDefault();
        HandleRemoveChallenge(challenge.id);
        console.log("Delete button clicked for challenge ID:", challenge.id);
    }


    const HandleEditButtonClick = (event) => {
        event.preventDefault();
        HandleEditChallenge(challenge.id, ageGroup, challengeLength);
        setToggledEdit(false);
    }

    return (
        <div className="challenge-card">
            <div className="challenge-title">{challenge.id}</div>
            <div className="challenge-details">
                <p><strong>Age Group: </strong> {challenge.ageGroup}</p>
                <p><strong>Challenge Length: </strong> {challenge.challengeLength}</p>
            </div>
            <div className="challenge-buttons">
                <button className="dbutton" onClick={HandleDeleteButtonClick}>Delete</button>
                <button className="ebutton" onClick={() => setToggledEdit(!toggledEdit)}>Edit</button>
            </div>

            {toggledEdit && (
                <div className="edit-form-container">
                    <form id="exampleForm">
                        <label htmlFor="group">Grupa de varsta: </label>
                        <select
                            value={ageGroup}
                            onChange={e => setAgeGroup(e.target.value)}
                            id="group"
                            name="group"
                            className="form-select"
                        >
                            <option value="Group_6_8">6-8 ani</option>
                            <option value="Group_9_11">9-11 ani</option>
                            <option value="Group_12_15">12-15 ani</option>
                        </select>

                        <br /><br />

                        <label htmlFor="length">Lungimea: </label>
                        <select
                            value={challengeLength}
                            onChange={e => setChallengeLength(e.target.value)}
                            id="length"
                            name="length"
                            className="form-select"
                        >
                            <option value="Length50">50 metri</option>
                            <option value="Length100">100 metri</option>
                            <option value="Length1000">1000 metri</option>
                            <option value="Length1500">1500 metri</option>
                        </select>

                        <br /><br />

                        <button type="submit" onClick={HandleEditButtonClick}  className="form-button">
                            Submit
                        </button>
                    </form>
                </div>
            )}
        </div>
    )
}

export default ChallengeComponent;