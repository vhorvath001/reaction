package org.reaction.engine.service;

import java.util.Calendar;

import org.reaction.common.contants.Constants;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.utils.ErrorHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class DefaultEventMachineService implements EventMachineService {


	private static final Logger LOGGER = LoggerFactory.getLogger(DefaultEventMachineService.class);
	
	@Autowired
	private EventService eventService;
	@Autowired
	private EventLifeService eventLifeService;
	@Autowired
	private ExecutionFlowMachineService executionFlowMachineService;
	@Autowired
	private ErrorHandler errorHandler;
	
	
	/*
	 * The Reader worker can report an event occurred in the log
	 * case 1 - the executionFlow needs only one event to be started AND 
	 *          the same executionFlow hasn't been started recently (the same executionFlow finished recently + ExecutionFlowEntity.timeBetweenExecutions > current time)
	 *        => start it
	 *        -> if the 2nd condition doesn't fulfil then ignore the exception
	 * case 2 - the executionFlow needs more events to be started AND 
	 *          this exception is the n-times one in the given period
	 *        => start it
	 *        -> if the exception is the first one then store an Event and EventLife (with WAITING_FOR_OTHERS status) record
	 *        -> if the exception is not the first one but not the last then 
	 *        		check if we are in the timeframe (first EventLife timestamp - current timestamp > ExecutionFlowEntity.multipleEventsTimeframe) then
	 *        			store the new EventLife record (with WAITING_FOR_OTHERS status)
	 *        		else 
	 *        			find the last EventLife record that is in the timeframe
	 *        			if found then
	 *        				creating a new Event record and attach this EventLife record to it (and delete the old Event and EventLife records -> likely shouldn't as these records can be handy for monitoring)
	 *        			else
	 *        				store an Event and EventLife (with WAITING_FOR_OTHERS status) record
	 */
	@Override
	public void processEvent(final Event event) throws ReactionExecutionFlowException {
		LOGGER.debug("Starting the processEvent method. \n{}", event);
		
		try {
			// get the latest finished event and latest event
			Event latestFinishedEvent = eventService.getLatestFinishedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
			LOGGER.trace("latestFinishedEvent = {}", latestFinishedEvent);
			Event latestEvent = eventService.getLatestEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
			LOGGER.trace("latestEvent = {}", latestEvent);
			
			// getting the status for the executionFlow start
			Status status = getStatus(Status.THE_BEGINNING, event, latestEvent, latestFinishedEvent);
			
			// start the executionFlow
			switch(status) {
				case START_SINGLE: 		executionFlowMachineService.startIt(event);
								   		break;
				case START_MULTIPLE: 	executionFlowMachineService.startIt(latestEvent);
				   					 	break;
				case END_OF_PROCESSING: // doing nothing
										break;
				default: throw new ReactionExecutionFlowException("Unexpected status when starting the executionFlow: " + status.name());
			}
		} catch(Throwable t) {
			LOGGER.error("Error happened when processing the event!", t);
			errorHandler.handleError(event, t);
		}
	}
	

	private Status getStatus(final Status status, final Event event, final Event latestEvent, final Event latestFinishedEvent) throws ReactionExecutionFlowException {
		LOGGER.debug("++++++++++++++++++ {} - {}", status.name(), status.getDescription());

		switch(status) {
			// the process has just started
			case THE_BEGINNING:
					// **************** case 1 ****************
					// the executionFlow needs only one event to start
					if (isOneEventNeeded(event)) {
						LOGGER.trace("The executionFlow needs only one event to start");
						// the same executionFlow isn't started recently (the same executionFlow finished recently + ExecutionFlowEntity.timeBetweenExecutions < current time)
						if (isSameExecutionFlowNotStarted(event, latestFinishedEvent)) {
							LOGGER.trace("The same executionFlow isn't started recently.");
							//start it
							return Status.START_SINGLE;
						}
						else {
							// ignore the exception
							LOGGER.warn("The event will be ignored as the same worklow has been started already!");
							return Status.END_OF_PROCESSING;
						}
					}
					// the executionFlow needs more events to be started
					else {
						LOGGER.trace("The executionFlow needs more events to start");
						return getStatus(Status.START_MULTIPLE, event, latestEvent, latestFinishedEvent);
					}

			// **************** case 2 ****************
			// the executionFlow needs more events to be started
			case START_MULTIPLE:
					// this exception is the n-times one in the given period
					if (isEventTheNtimes(event, latestEvent)) {
						// the same executionFlow isn't started recently (the same executionFlow finished recently + ExecutionFlowEntity.timeBetweenExecutions < current time)
						if (isSameExecutionFlowNotStarted(event, latestFinishedEvent)) {
							LOGGER.trace("The same executionFlow isn't started recently.");
							//start it
							return Status.START_MULTIPLE;
						}
						else {
							// ignore the exception
							LOGGER.warn("The event will be ignored as the same worklow has been started already!");
							event.setStatus(EventStatusEnum.IGNORED);
							saveEvent(event);
							return Status.END_OF_PROCESSING;
						}
					} else {
						return Status.END_OF_PROCESSING;
					}

			default: 
					throw new ReactionExecutionFlowException("Unexpected status when processing the event: " + status.name());
		}
		
	}

	
	private boolean isEventTheNtimes(Event event, Event latestEvent) {
		// there isn't latest event yet
		if (latestEvent == null) {
			LOGGER.debug("There isn't latest event yet -> creating a new Event + EventLife record");
			// creating a new Event + EventLife record
			event.setStatus(EventStatusEnum.WAITING_FOR_OTHERS);
			saveEventLife( saveEvent(event));
			return false;
		} else {
			// this exception is the n-times one in the given period
			//    check if it is in the given period: now - firstEventArrived < multipleEventsTimeframe*1000
			LOGGER.trace("Is {} smaller than {} ?", Calendar.getInstance().getTimeInMillis() - latestEvent.getFirstEventArrived().getTimeInMillis(), (latestEvent.getErrorDetector().getExecutionFlow().getMultipleEventsTimeframe() * 1000));
			if ( Calendar.getInstance().getTimeInMillis() - latestEvent.getFirstEventArrived().getTimeInMillis() < (latestEvent.getErrorDetector().getExecutionFlow().getMultipleEventsTimeframe() * 1000) ) {
				LOGGER.debug("The event is in the given period.");
				//    check if it is the n-times one
				int cnt = eventLifeService.getCountByEventAndEventStatus(latestEvent, EventStatusEnum.WAITING_FOR_OTHERS);
				int multipleEventsCnt = latestEvent.getErrorDetector().getExecutionFlow().getMultipleEventsCnt();
				LOGGER.debug("The count of the eventLife records (without the current one) is {} and the count needed to start the executionFlow is {}.", cnt, multipleEventsCnt);
				if (cnt == multipleEventsCnt - 1) {
					LOGGER.debug("The current one is the n-th event so the executionFlow has to start.");
					// inserting an EventLife record with WAITING_FOR_OTHERS status
					saveEventLife(latestEvent);
					return true;
				} else if (cnt > multipleEventsCnt - 1) {
					LOGGER.debug("The latest stored Event has all the necessary EventLife records to start the executionFlow (likely it has started already) so new Event and EventLife (with WAITING_FOR_OTHERS status) records have to be stored.");
					// creating a new Event + EventLife record with WAITING_FOR_OTHERS status
					event.setStatus(EventStatusEnum.WAITING_FOR_OTHERS);
					Event savedEvent = saveEvent(event);
					saveEventLife(savedEvent);
					return false;
				} else {
					LOGGER.debug("We don't have the necessary number of the EventLife records to start the executionFlow, inserting a new EventLife (with WAITING_FOR_OTHERS status) record.");
					// inserting an EventLife record with WAITING_FOR_OTHERS status
					saveEventLife(latestEvent);
					return false;
				}
			} else {
				LOGGER.debug("The event has arrived too late so it cannot be used for the latest event. Creating a new Event record and EventLife entity.");
				// the event has arrived too late so it cannot be used for the latest event (i.e. cannot be inserted it as a WAITING_FOR_OTHERS EventLife)
				// however it doesn't mean that we have to leave it to be lost => creating a new Event record and EventLife entity with WAITING_FOR_OTHERS status
				event.setStatus(EventStatusEnum.WAITING_FOR_OTHERS);
				Event savedEvent = saveEvent(event);
				saveEventLife( savedEvent);
				return false;
			}
		}
	}


	private EventLife saveEventLife(Event event) {
		// storing an eventLife
		Calendar now = Calendar.getInstance();
		
		Think it again! not saving more event life records
		
		EventLife eventLife = EventLife.builder()
									   .date(now)
									   .event(event)
									   .eventStatus(EventStatusEnum.WAITING_FOR_OTHERS)
									   .order(-3).build();
		EventLife savedEventLife = eventLifeService.save( eventLife );
		LOGGER.debug("The following EvenLife is saved: \n{}", savedEventLife);
		return savedEventLife;
	}


	private Event saveEvent(Event event) {
		// storing an event
		Calendar now = Calendar.getInstance();
		event.setFirstEventArrived(now);
		Event savedNewEvent = eventService.save(event);
		LOGGER.debug("The following Event is saved: \n{}", savedNewEvent);
		return savedNewEvent;
	}

	
	// the same executionFlow hasn't been started recently (the same executionFlow finished recently + ExecutionFlowEntity.timeBetweenExecutions > current time)
	private boolean isSameExecutionFlowNotStarted(Event event, Event latestFinishedEvent) {
		if (latestFinishedEvent == null) {
			LOGGER.trace("There isn't latest event yet.");
			return true;
		} else if (latestFinishedEvent.getEndDate() == null) {
			LOGGER.trace("The endDate of the same succesful executionFlow is null.");
			return true;
		} else {
			int timeBetweenExecutions = event.getErrorDetector().getExecutionFlow().getTimeBetweenExecutions() == null ? 0 : event.getErrorDetector().getExecutionFlow().getTimeBetweenExecutions(); 
			boolean b = latestFinishedEvent.getEndDate().getTimeInMillis() + (timeBetweenExecutions * 1000) < Calendar.getInstance().getTimeInMillis();
			LOGGER.trace("The endDate of the same succesful executionFlow is {}, the time needed between executions is {} sec and the value of the isSameExecutionFlowNotStarted is {}.", Constants.getDateFormat().format(latestFinishedEvent.getEndDate().getTime()), timeBetweenExecutions, b);
			return b;
		}
	}


	private boolean isOneEventNeeded(Event event) {
		return event.getErrorDetector().getExecutionFlow().getMultipleEventsCnt() == null;
	}
	

enum Status {
	
	THE_BEGINNING("Start the processing"),
	START_SINGLE("Start a single executionFlow"),
	START_MULTIPLE("Start a executionFlow that need more events to be started"),
	END_OF_PROCESSING("Finish the processing")
	;
	
	private String description = null;
	
	private Status(String description) {
		this.description = description;
	}
	
	public String getDescription() {
		return description;
	}
	
}

}