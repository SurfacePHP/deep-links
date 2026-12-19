mod abi;

use serde_json::{json, Value};
use std::{
    sync::{
        mpsc::{self, Receiver, TryRecvError},
        Mutex,
    },
    time::Instant,
};
type Reply = Result<Value, String>;
struct Job {
    id: String,
    start: Instant,
    rx: Receiver<Reply>,
}
static JOB: Mutex<Option<Job>> = Mutex::new(None);
fn dispatch(op: &str, p: &Value) -> Reply {
    let mut slot = JOB.lock().map_err(|_| "worker unavailable")?;
    if op == "poll" {
        let job = slot
            .as_ref()
            .filter(|j| p["request"] == j.id)
            .ok_or("unknown request")?;
        let result = match job.rx.try_recv() {
            Ok(v) => v.map(|v| json!({"done":true,"value":v})),
            Err(TryRecvError::Empty) if job.start.elapsed().as_secs() < 600 => {
                return Ok(json!({"done":false}))
            }
            _ => Err("worker interrupted or timed out".into()),
        };
        *slot = None;
        return result;
    }
    if slot
        .as_ref()
        .is_some_and(|j| j.start.elapsed().as_secs() < 600)
    {
        return Err("busy".into());
    }
    static NEXT: std::sync::atomic::AtomicU64 = std::sync::atomic::AtomicU64::new(1);
    let id = NEXT
        .fetch_add(1, std::sync::atomic::Ordering::Relaxed)
        .to_string();
    let (tx, rx) = mpsc::channel();
    let op = op.to_owned();
    let p = p.clone();
    std::thread::Builder::new()
        .spawn(move || {
            let _ = tx.send(perform(&op, &p).map_err(|e| e.to_string()));
        })
        .map_err(|_| "cannot spawn worker")?;
    *slot = Some(Job {
        id: id.clone(),
        rx,
        start: Instant::now(),
    });
    Ok(json!({"request":id}))
}
type Outcome<T = Value> = Result<T, Box<dyn std::error::Error>>;

use std::{collections::VecDeque, sync::OnceLock};
fn valid(raw: &str, scheme: &str) -> bool {
    raw.len() <= 8192
        && !raw.chars().any(|c| c.is_control() || c == '\\')
        && url::Url::parse(raw).is_ok_and(|u| {
            u.scheme().eq_ignore_ascii_case(scheme)
                && u.host_str() == Some("open")
                && u.port().is_none()
                && u.username().is_empty()
                && u.password().is_none()
        })
}
fn perform(op: &str, _: &Value) -> Outcome {
    if op != "next" {
        return Err("unknown operation".into());
    }
    let scheme = std::env::var("SURFACE_APP_ID")?;
    static LINKS: OnceLock<Mutex<VecDeque<String>>> = OnceLock::new();
    let links = LINKS.get_or_init(|| {
        Mutex::new(
            std::env::args_os()
                .skip(1)
                .filter_map(|s| s.into_string().ok())
                .filter(|s| valid(s, &scheme))
                .take(16)
                .collect(),
        )
    });
    let link = links.lock().map_err(|_| "queue unavailable")?.pop_front();
    Ok(json!(link))
}
#[test]
fn validate() {
    assert!(valid("dev.example://open/a", "dev.example"));
    assert!(!valid("dev.example://open@attacker/a", "dev.example"));
}
