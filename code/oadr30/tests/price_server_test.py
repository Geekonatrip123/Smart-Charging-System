from oadr30.vtn import VTNOps
from oadr30.log import oadr3_log_critical
from oadr30.price_server_client import PriceServerClient
from oadr30.config import OADR3Config, OlivinePriceServer
from oadr30.scheduler import EventScheduler
from oadr30.values_map import ValuesMap
import json, time, traceback

def scheduler_callback(segment:ValuesMap):
    print(segment)

def scheduler_future_callback(segment:ValuesMap):
    print(segment)

def main():
    try:
        OADR3Config.duration_scale = 1/360
        OADR3Config.events_start_now = True
        
        # Get events from Olivine price server
        client = PriceServerClient(OlivinePriceServer.getUrl('hourly', 'fall', 'price'))
        events = client.getEvents()
        
        client = PriceServerClient(OlivinePriceServer.getUrl('hourly', 'fall', 'ghg'))
        ghgEvents = client.getEvents()
        
        events.appendEvents(ghgEvents)  # combine them
        
        # Connect to your local VTN server
        base_url = "http://localhost:3000"
        auth_url = "/auth/token"
        client_id = "admin"  # Changed to ven-manager
        client_secret = "admin"
        
        print(f"Connecting to VTN at {base_url}")
        
        vtn = VTNOps(
            base_url=base_url,
            auth_url=auth_url,
            client_id=client_id,
            client_secret=client_secret,
            auth_token_url_is_json=False
        )
        
        # Use program ID "0"
        program_id = "0"
        
        print(f"Getting program '{program_id}'...")
        program = vtn.get_program(program_id)
        
        if not program:
            print(f"Program '{program_id}' not found, creating it...")
            program = vtn.create_program(program_id, programName="Default Program")
            if not program:
                print(f"Failed to create program '{program_id}'")
                return
            print(f"Successfully created program '{program_id}'")
        else:
            print(f"Found existing program '{program_id}'")
        
        # Create events
        print(f"Creating events in program '{program_id}'...")
        success = vtn.create_events(events)
        if success is not False:  # Check if not explicitly False
            print("Events created successfully")
        else:
            print("Failed to create events")
        
    except Exception as ex:
        print(f"Error: {ex}")
        traceback.print_exc()
        oadr3_log_critical("main failed")

if __name__ == "__main__":
    main()